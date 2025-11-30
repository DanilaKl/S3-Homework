package homework.filechange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UserStatisticsDto(@JsonProperty("files_count") int filesCount,
                                @JsonProperty("occupied_space") long occupiedSpace) {

}
