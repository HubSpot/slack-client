package com.hubspot.slack.client;

import static org.assertj.core.api.Assertions.assertThat;

import com.hubspot.algebra.Result;
import com.hubspot.slack.client.methods.params.bots.BotsInfoParams;
import com.hubspot.slack.client.models.response.SlackError;
import com.hubspot.slack.client.models.response.SlackErrorType;
import com.hubspot.slack.client.models.response.bots.BotsInfoResponse;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class BotsInfoWebClientTest {

  private static final String BOT_ID = "B0CUH69JWTB";
  private static final String TEAM_ID = "T024G0P55";
  private static final String TOKEN = "xoxb-test-token";
  private static final String BOT_NOT_FOUND_BODY =
    "{\"ok\": false, \"error\": \"bot_not_found\"}";
  private static final String BOT_BODY =
    "{\"ok\": true, \"bot\": {\"id\": \"B0CUH69JWTB\", \"deleted\": false, \"name\": \"Google Calendar\", \"app_id\": \"ADZ494LHY\"}}";

  private final AtomicReference<String> responseBody = new AtomicReference<>();
  private final AtomicReference<String> requestPath = new AtomicReference<>();
  private final AtomicReference<String> requestForm = new AtomicReference<>();
  private final AtomicReference<String> requestAuthorization = new AtomicReference<>();

  private HttpServer server;
  private SlackClient slackClient;

  @Before
  public void setUp() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
      "/",
      exchange -> {
        requestPath.set(exchange.getRequestURI().getPath());
        requestAuthorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
        requestForm.set(
          new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)
        );
        byte[] body = responseBody.get().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
      }
    );
    server.start();

    String basePath = "http://127.0.0.1:" + server.getAddress().getPort() + "/api";
    slackClient =
      SlackClientFactory
        .defaultFactory()
        .create(
          SlackClientRuntimeConfig
            .builder()
            .setTokenSupplier(() -> TOKEN)
            .setSlackApiBasePath(() -> basePath)
            .build()
        );
  }

  @After
  public void tearDown() {
    server.stop(0);
  }

  @Test
  public void itReturnsBotNotFoundErrorWhenSlackDoesNotKnowTheBot() {
    responseBody.set(BOT_NOT_FOUND_BODY);

    Result<BotsInfoResponse, SlackError> result = slackClient
      .getBotInfo(BotsInfoParams.builder().setBotId(BOT_ID).build())
      .join();

    assertThat(result.isErr()).isTrue();
    SlackError error = result.unwrapErrOrElseThrow();
    assertThat(error.getType()).isEqualTo(SlackErrorType.BOT_NOT_FOUND);
    assertThat(error.getError()).isEqualTo("bot_not_found");
  }

  @Test
  public void itSendsTheBotIdAsAFormParameterWithTheBotToken() {
    responseBody.set(BOT_BODY);

    Result<BotsInfoResponse, SlackError> result = slackClient
      .getBotInfo(BotsInfoParams.builder().setBotId(BOT_ID).build())
      .join();

    assertThat(requestPath.get()).isEqualTo("/api/bots.info");
    assertThat(requestAuthorization.get()).isEqualTo("Bearer " + TOKEN);
    assertThat(requestForm.get()).isEqualTo("bot=" + BOT_ID);
    assertThat(result.unwrapOrElseThrow().getBot().getName()).contains("Google Calendar");
    assertThat(result.unwrapOrElseThrow().getBot().getAppId()).contains("ADZ494LHY");
  }

  @Test
  public void itSendsTeamIdOnlyWhenSet() {
    responseBody.set(BOT_BODY);

    slackClient
      .getBotInfo(BotsInfoParams.builder().setBotId(BOT_ID).setTeamId(TEAM_ID).build())
      .join();

    assertThat(requestForm.get())
      .contains("bot=" + BOT_ID)
      .contains("team_id=" + TEAM_ID);
  }
}
