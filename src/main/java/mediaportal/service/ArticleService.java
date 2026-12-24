package mediaportal.service;

import mediaportal.dto.ArticleRequest;
import mediaportal.dto.ArticleResponse;
import mediaportal.entity.Article;
import mediaportal.exception.NotFoundException;
import mediaportal.repository.ArticleRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArticleService {

    private final ArticleRepository repository;

    public ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    public List<ArticleResponse> getAll() {
        return repository.findAll().stream().map(ArticleResponse::from).toList();
    }

    @Cacheable("articles")
    public ArticleResponse getById(Long id) {
        return ArticleResponse.from(findArticle(id));
    }

    public ArticleResponse create(ArticleRequest request) {
        Article article = new Article(request.title(), request.content(), request.author(), request.publicationDate());
        return ArticleResponse.from(repository.save(article));
    }

    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public ArticleResponse update(Long id, ArticleRequest request) {
        Article article = findArticle(id);
        article.update(request.title(), request.content(), request.author(), request.publicationDate());
        return ArticleResponse.from(article);
    }

    @Transactional
    @CacheEvict("articles")
    public void delete(Long id) {
        repository.delete(findArticle(id));
    }

    private Article findArticle(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Article " + id + " not found"));
    }
}
