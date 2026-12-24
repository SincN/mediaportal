package mediaportal.dto;

import mediaportal.entity.Video;

import java.io.Serializable;

public record VideoResponse(Long id, String title, String url, int durationSeconds) implements Serializable {

    public static VideoResponse from(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }
}
