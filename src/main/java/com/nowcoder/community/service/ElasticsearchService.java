package com.nowcoder.community.service;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.nowcoder.community.dao.elasticsearch.DiscussPostRepository;
import com.nowcoder.community.entity.DiscussPost;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ElasticsearchService {

    @Autowired
    private DiscussPostRepository discussRepository;

    @Autowired
    private ElasticsearchTemplate elasticTemplate;

    public void saveDiscussPost(DiscussPost post) {
        discussRepository.save(post);
    }

    public void deleteDiscussPost(int id) {
        discussRepository.deleteById(id);
    }

    public Page<DiscussPost> searchDiscussPost(String keyword, int current, int limit) {
        HighlightField titleField = new HighlightField("title");
        HighlightField contentField = new HighlightField("content");

        Highlight highlight = new Highlight(
                List.of(titleField, contentField)
        );

        NativeQuery searchQuery = new NativeQueryBuilder()
                .withQuery(QueryBuilders.multiMatch(m -> m
                                .query(keyword)
                                .fields("title", "content")
                        )
                )
                .withSort(s -> s
                        .field(f -> f
                                .field("type")  // 按 type 字段排序
                                .order(SortOrder.Desc) // 倒序
                        )
                )
                .withSort(s -> s
                        .field(f -> f
                                .field("score")  // 按 score 字段排序
                                .order(SortOrder.Desc) // 倒序
                        )
                )
                .withSort(s -> s
                        .field(f -> f
                                .field("createTime")  // 按 createTime 字段排序
                                .order(SortOrder.Desc) // 倒序
                        )
                )
                .withPageable(PageRequest.of(current, limit))
                .withHighlightQuery(new HighlightQuery(highlight, DiscussPost.class))
                .build();

        SearchHits<DiscussPost> searchHits = elasticTemplate.search(
                searchQuery,
                DiscussPost.class
        );

        // 处理结果和高亮
        List<DiscussPost> posts = searchHits.getSearchHits().stream()
                .map(hit -> {
                    DiscussPost post = hit.getContent();

                    // 获取高亮内容
                    Map<String, List<String>> highlightFields = hit.getHighlightFields();
                    if (highlightFields.containsKey("title")) {
                        post.setTitle(highlightFields.get("title").get(0));
                    }
                    if (highlightFields.containsKey("content")) {
                        post.setContent(highlightFields.get("content").get(0));
                    }

                    return post;
                })
                .collect(Collectors.toList());
        return new PageImpl<>(
                posts,
                PageRequest.of(current, limit),
                searchHits.getTotalHits()
        );
    }

}
