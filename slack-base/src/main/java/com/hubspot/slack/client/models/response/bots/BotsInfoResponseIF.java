package com.hubspot.slack.client.models.response.bots;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hubspot.immutables.style.HubSpotStyle;
import com.hubspot.slack.client.models.bots.SlackBot;
import com.hubspot.slack.client.models.response.SlackResponse;
import org.immutables.value.Value.Immutable;

@Immutable
@HubSpotStyle
public interface BotsInfoResponseIF extends SlackResponse {
  @JsonProperty("bot")
  SlackBot getBot();
}
