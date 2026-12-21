package com.hubspot.slack.client.methods.params.bots;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hubspot.immutables.style.HubSpotStyle;
import org.immutables.value.Value.Immutable;

@Immutable
@HubSpotStyle
public interface BotsInfoParamsIF {
  @JsonProperty("bot")
  String getBotId();
}
