package com.hubspot.slack.client.models.bots;

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.hubspot.immutables.style.HubSpotStyle;
import java.util.Optional;
import org.immutables.value.Value.Default;
import org.immutables.value.Value.Immutable;

@Immutable
@HubSpotStyle
@JsonNaming(SnakeCaseStrategy.class)
public interface SlackBotIF {
  String getId();

  @Default
  default boolean isDeleted() {
    return false;
  }

  Optional<String> getName();

  Optional<String> getAppId();
}
