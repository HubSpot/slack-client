package com.hubspot.slack.client.methods.params.bots;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hubspot.immutables.style.HubSpotStyle;
import java.util.Optional;
import org.immutables.value.Value.Immutable;

@Immutable
@HubSpotStyle
@JsonInclude(Include.NON_EMPTY)
public interface BotsInfoParamsIF {
  @JsonProperty("bot")
  String getBotId();

  @JsonProperty("team_id")
  Optional<String> getTeamId();
}
