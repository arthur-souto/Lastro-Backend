package br.com.lastro.lastro_backend.rules;

import br.com.lastro.lastro_backend.exceptions.ResourceNotFoundException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum SizeRange {
  ONE_TO_10("1-10"),
  ELEVEN_TO_50("11-50"),
  FIFTY_ONE_TO_200("51-200"),
  TWO_HUNDRED_PLUS("201+");

  private final String label;

  SizeRange(String label) {
    this.label = label;
  }

  @JsonValue
  public String getLabel() {
    return label;
  }

  @JsonCreator // deserialization: "1-10" -> enum
  public static SizeRange fromLabel(String label) {
    for (SizeRange range : values()) {
      if (range.label.equalsIgnoreCase(label)) {
        return range;
      }
    }
    throw new ResourceNotFoundException("Unknown size range: " + label, label);
  }
}
