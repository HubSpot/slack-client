package com.hubspot.slack.client.models.response;

import static org.assertj.core.api.Assertions.assertThat;

import com.hubspot.slack.client.TestMappers;
import com.hubspot.slack.client.methods.params.bots.BotsInfoParams;
import com.hubspot.slack.client.models.response.bots.BotsInfoResponse;
import com.hubspot.slack.client.models.response.users.UsersInfoResponse;
import org.junit.Test;

public class SlackResponseTest {

  private static final String ERROR_RESPONSE_SINGLE_ERROR =
    "{\n" + "    \"ok\": false,\n" + "    \"error\": \"something_bad\"\n" + "}";

  private static final String ERROR_RESPONSE_MULTIPLE_ERRORS =
    "{\"ok\":false, \"errors\":[{\"ok\":false, \"error\":\"cant_invite_self\"}]}";

  private static final String BOT_RESPONSE =
    "{\"ok\": true, \"bot\": {\"id\": \"B0CUH69JWTB\", \"deleted\": false, \"name\": \"Google Calendar\", \"updated\": 1797839499, \"app_id\": \"ADZ494LHY\", \"user_id\": \"U0CU9316743\", \"icons\": {\"image_36\": \"https://example.com/bot_36.png\"}}}";

  private static final String BOT_RESPONSE_WITHOUT_APP_ID =
    "{\"ok\": true, \"bot\": {\"id\": \"B0CUH69JWTB\", \"deleted\": true, \"name\": \"Legacy Bot\"}}";

  private static final String USER_RESPONSE =
    "{\n" +
    "    \"ok\": true,\n" +
    "    \"user\": {\n" +
    "        \"id\": \"W012A3CDE\",\n" +
    "        \"team_id\": \"T012AB3C4\",\n" +
    "        \"name\": \"spengler\",\n" +
    "        \"deleted\": false,\n" +
    "        \"color\": \"9f69e7\",\n" +
    "        \"real_name\": \"Egon Spengler\",\n" +
    "        \"tz\": \"America/Los_Angeles\",\n" +
    "        \"tz_label\": \"Pacific Daylight Time\",\n" +
    "        \"tz_offset\": -25200,\n" +
    "        \"is_admin\": true,\n" +
    "        \"is_owner\": false,\n" +
    "        \"is_primary_owner\": false,\n" +
    "        \"is_restricted\": false,\n" +
    "        \"is_ultra_restricted\": false,\n" +
    "        \"is_bot\": false,\n" +
    "        \"is_stranger\": false,\n" +
    "        \"updated\": 1502138686,\n" +
    "        \"is_app_user\": false,\n" +
    "        \"has_2fa\": false,\n" +
    "        \"locale\": \"en-US\"\n" +
    "    }\n" +
    "}";

  @Test
  public void itDoesDeserializeErrorResponse() throws Exception {
    SlackErrorResponse errorResponse = TestMappers.OBJECT_MAPPER.readValue(
      ERROR_RESPONSE_SINGLE_ERROR,
      SlackErrorResponse.class
    );

    assertThat(errorResponse.isOk()).isFalse();
    assertThat(errorResponse.getError()).isPresent();
    assertThat(errorResponse.getError().get().getType())
      .isEqualTo(SlackErrorType.UNKNOWN);

    SlackErrorResponse errorMultipleResponse = TestMappers.OBJECT_MAPPER.readValue(
      ERROR_RESPONSE_MULTIPLE_ERRORS,
      SlackErrorResponse.class
    );

    assertThat(errorMultipleResponse.isOk()).isFalse();
    assertThat(errorMultipleResponse.getError()).isNotPresent();
    assertThat(errorMultipleResponse.getErrors()).isNotEmpty();
    assertThat(errorMultipleResponse.getErrors().get(0).getError())
      .isEqualTo("cant_invite_self");
  }

  @Test
  public void itDoesDeserializeUserResponse() throws Exception {
    UsersInfoResponse userResponse = TestMappers.OBJECT_MAPPER.readValue(
      USER_RESPONSE,
      UsersInfoResponse.class
    );

    assertThat(userResponse.isOk()).isTrue();
    assertThat(userResponse.getUser().getUsername()).isPresent();
    assertThat(userResponse.getUser().getUsername().get()).isEqualTo("spengler");
  }

  @Test
  public void itDoesDeserializeBotResponse() throws Exception {
    BotsInfoResponse botResponse = TestMappers.OBJECT_MAPPER.readValue(
      BOT_RESPONSE,
      BotsInfoResponse.class
    );

    assertThat(botResponse.isOk()).isTrue();
    assertThat(botResponse.getBot().getId()).isEqualTo("B0CUH69JWTB");
    assertThat(botResponse.getBot().isDeleted()).isFalse();
    assertThat(botResponse.getBot().getName()).contains("Google Calendar");
    assertThat(botResponse.getBot().getAppId()).contains("ADZ494LHY");
  }

  @Test
  public void itDoesDeserializeBotNotFoundError() throws Exception {
    SlackErrorResponse errorResponse = TestMappers.OBJECT_MAPPER.readValue(
      "{\"ok\": false, \"error\": \"bot_not_found\"}",
      SlackErrorResponse.class
    );

    assertThat(errorResponse.isOk()).isFalse();
    assertThat(errorResponse.getError().get().getType())
      .isEqualTo(SlackErrorType.BOT_NOT_FOUND);
  }

  @Test
  public void itDoesDeserializeBotResponseWithoutAppId() throws Exception {
    BotsInfoResponse botResponse = TestMappers.OBJECT_MAPPER.readValue(
      BOT_RESPONSE_WITHOUT_APP_ID,
      BotsInfoResponse.class
    );

    assertThat(botResponse.getBot().isDeleted()).isTrue();
    assertThat(botResponse.getBot().getAppId()).isEmpty();
  }

  @Test
  public void itDoesDeserializeBotResponseWithoutNameAndDeleted() throws Exception {
    BotsInfoResponse botResponse = TestMappers.OBJECT_MAPPER.readValue(
      "{\"ok\": true, \"bot\": {\"id\": \"B0CUH69JWTB\"}}",
      BotsInfoResponse.class
    );

    assertThat(botResponse.getBot().getId()).isEqualTo("B0CUH69JWTB");
    assertThat(botResponse.getBot().isDeleted()).isFalse();
    assertThat(botResponse.getBot().getName()).isEmpty();
  }

  @Test
  public void itSerializesBotInfoParamsWithoutTeamIdWhenNotSet() throws Exception {
    String json = TestMappers.OBJECT_MAPPER.writeValueAsString(
      BotsInfoParams.builder().setBotId("B0CUH69JWTB").build()
    );

    assertThat(json).contains("\"bot\":\"B0CUH69JWTB\"").doesNotContain("team_id");
  }

  @Test
  public void itSerializesBotInfoParamsWithTeamId() throws Exception {
    String json = TestMappers.OBJECT_MAPPER.writeValueAsString(
      BotsInfoParams.builder().setBotId("B0CUH69JWTB").setTeamId("T024G0P55").build()
    );

    assertThat(json).contains("\"team_id\":\"T024G0P55\"");
  }
}
