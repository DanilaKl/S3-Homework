package homework.filechange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ShareLinkRequestDto(@JsonProperty("expires_in") long expiresIn) {

}
