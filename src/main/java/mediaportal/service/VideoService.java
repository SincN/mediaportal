package mediaportal.service;

import mediaportal.dto.VideoRequest;
import mediaportal.dto.VideoResponse;
import mediaportal.entity.Video;
import mediaportal.exception.NotFoundException;
import mediaportal.repository.VideoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VideoService {

    private final VideoRepository repository;

    public VideoService(VideoRepository repository) {
        this.repository = repository;
    }

    public List<VideoResponse> getAll() {
        return repository.findAll().stream().map(VideoResponse::from).toList();
    }

    @Cacheable("videos")
    public VideoResponse getById(Long id) {
        return VideoResponse.from(findVideo(id));
    }

    public VideoResponse create(VideoRequest request) {
        Video video = new Video(request.title(), request.url(), request.durationSeconds());
        return VideoResponse.from(repository.save(video));
    }

    @Transactional
    @CacheEvict(value = "videos", key = "#id")
    public VideoResponse update(Long id, VideoRequest request) {
        Video video = findVideo(id);
        video.update(request.title(), request.url(), request.durationSeconds());
        return VideoResponse.from(video);
    }

    @Transactional
    @CacheEvict("videos")
    public void delete(Long id) {
        repository.delete(findVideo(id));
    }

    private Video findVideo(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Video " + id + " not found"));
    }
}
