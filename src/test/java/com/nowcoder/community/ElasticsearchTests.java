package com.nowcoder.community;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.nowcoder.community.dao.DiscussPostMapper;
import com.nowcoder.community.dao.elasticsearch.DiscussPostRepository;
import com.nowcoder.community.entity.DiscussPost;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.test.context.ContextConfiguration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@SpringBootTest
@ContextConfiguration(classes = CommunityApplication.class)
public class ElasticsearchTests {

    @Autowired
    private DiscussPostMapper discussMapper;

    @Autowired
    private DiscussPostRepository discussRepository;

    @Autowired
    private ElasticsearchTemplate elasticTemplate;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Test
    public void testInsert() {
        discussRepository.save(discussMapper.selectDiscussPostById(241));
        discussRepository.save(discussMapper.selectDiscussPostById(242));
        discussRepository.save(discussMapper.selectDiscussPostById(243));
    }

    @Test
    public void testInsertList() {
        discussRepository.saveAll(discussMapper.selectDiscussPosts(101, 0, 100, 0));
        discussRepository.saveAll(discussMapper.selectDiscussPosts(102, 0, 100, 0));
        discussRepository.saveAll(discussMapper.selectDiscussPosts(103, 0, 100, 0));
        discussRepository.saveAll(discussMapper.selectDiscussPosts(111, 0, 100, 0));
        discussRepository.saveAll(discussMapper.selectDiscussPosts(112, 0, 100, 0));
        discussRepository.saveAll(discussMapper.selectDiscussPosts(131, 0, 100, 0));
        discussRepository.saveAll(discussMapper.selectDiscussPosts(132, 0, 100, 0));
        discussRepository.saveAll(discussMapper.selectDiscussPosts(133, 0, 100, 0));
        discussRepository.saveAll(discussMapper.selectDiscussPosts(134, 0, 100, 0));
    }

    @Test
    public void testUpdate() {
        DiscussPost post = discussMapper.selectDiscussPostById(231);
        post.setContent("我是新人，使劲灌水。");
        discussRepository.save(post);
    }

    @Test
    public void testDelete() {
        // discussRepository.deleteById(231);
        discussRepository.deleteAll();
    }

    @Test
    public void testSearchByOperations() {

        HighlightField titleField = new HighlightField("title");
        HighlightField contentField = new HighlightField("content");

        Highlight highlight = new Highlight(
                List.of(titleField, contentField)
        );

        NativeQuery searchQuery = new NativeQueryBuilder()
                .withQuery(QueryBuilders.multiMatch(m -> m
                                .query("互联网寒冬")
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
                .withPageable(PageRequest.of(0, 10))
                .withHighlightQuery(new HighlightQuery(highlight, DiscussPost.class))
                .build();

        SearchHits<DiscussPost> searchHits = elasticsearchOperations.search(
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

        // 如果需要 Page 对象
        Page<DiscussPost> page = new PageImpl<>(
                posts,
                PageRequest.of(0, 10),
                searchHits.getTotalHits()
        );
        System.out.println(page.getTotalElements());
        System.out.println(page.getTotalPages());
        System.out.println(page.getNumber());
        System.out.println(page.getSize());
        for (DiscussPost post : page) {
            System.out.println(post);
        }
    }

    @Test
    public void testSearchByTemplate() {

        HighlightField titleField = new HighlightField("title");
        HighlightField contentField = new HighlightField("content");

        Highlight highlight = new Highlight(
                List.of(titleField, contentField)
        );

        NativeQuery searchQuery = new NativeQueryBuilder()
                .withQuery(QueryBuilders.multiMatch(m -> m
                                .query("互联网寒冬")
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
                .withPageable(PageRequest.of(0, 10))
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

        // 如果需要 Page 对象
        Page<DiscussPost> page = new PageImpl<>(
                posts,
                PageRequest.of(0, 10),
                searchHits.getTotalHits()
        );
        System.out.println(page.getTotalElements());
        System.out.println(page.getTotalPages());
        System.out.println(page.getNumber());
        System.out.println(page.getSize());
        for (DiscussPost post : page) {
            System.out.println(post);
        }
    }

}
