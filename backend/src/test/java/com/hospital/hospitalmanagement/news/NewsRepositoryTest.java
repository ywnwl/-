package com.hospital.hospitalmanagement.news;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospital.hospitalmanagement.common.CommonStatus;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class NewsRepositoryTest {
    @Autowired
    private NewsRepository newsRepository;

    @Test
    void findsActiveNewsByTypeNewestFirst() {
        newsRepository.save(news("旧新闻", NewsType.NEWS, CommonStatus.ACTIVE, LocalDateTime.now().minusDays(1)));
        newsRepository.save(news("新新闻", NewsType.NEWS, CommonStatus.ACTIVE, LocalDateTime.now()));
        newsRepository.save(news("停用新闻", NewsType.NEWS, CommonStatus.DISABLED, LocalDateTime.now().plusDays(1)));

        var results = newsRepository.findByTypeAndStatusOrderByPublishedAtDesc(NewsType.NEWS, CommonStatus.ACTIVE);

        assertThat(results).extracting(News::getTitle).containsExactly("新新闻", "旧新闻");
    }

    private News news(String title, NewsType type, CommonStatus status, LocalDateTime publishedAt) {
        News news = new News();
        news.setTitle(title);
        news.setContent(title + "内容");
        news.setType(type);
        news.setStatus(status);
        news.setPublishedAt(publishedAt);
        return news;
    }
}
