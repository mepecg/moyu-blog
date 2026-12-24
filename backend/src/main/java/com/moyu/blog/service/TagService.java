package com.moyu.blog.service;

import com.moyu.blog.domain.ArticleStatus;
import com.moyu.blog.domain.Tag;
import com.moyu.blog.dto.ContentDtos.TagDto;
import com.moyu.blog.dto.ContentDtos.TagRequest;
import com.moyu.blog.exception.ApiException;
import com.moyu.blog.repository.ArticleRepository;
import com.moyu.blog.repository.TagRepository;
import com.moyu.blog.util.SlugUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final ArticleRepository articleRepository;

    public TagService(TagRepository tagRepository, ArticleRepository articleRepository) {
        this.tagRepository = tagRepository;
        this.articleRepository = articleRepository;
    }

    @Transactional(readOnly = true)
    public List<TagDto> listPublic() {
        return tagRepository.findAllByOrderByNameAsc().stream()
                .map(t -> new TagDto(t.getId(), t.getName(), t.getSlug(),
                        articleRepository.countByStatusAndTagsId(ArticleStatus.PUBLISHED, t.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TagDto> listAdmin() {
        return tagRepository.findAllByOrderByNameAsc().stream()
                .map(t -> new TagDto(t.getId(), t.getName(), t.getSlug(),
                        articleRepository.countByTagsId(t.getId())))
                .toList();
    }

    @Transactional
    public TagDto create(TagRequest request) {
        String name = request.name().trim();
        if (tagRepository.existsByNameIgnoreCase(name)) {
            throw new ApiException(HttpStatus.CONFLICT, "该标签名称已存在");
        }
        Tag tag = new Tag();
        tag.setName(name);
        String requestedSlug = request.slug() == null ? "" : SlugUtils.slugify(request.slug());
        String base = requestedSlug.isBlank() ? SlugUtils.slugify(name) : requestedSlug;
        tag.setSlug(SlugUtils.uniqueSlug(base, tagRepository::existsBySlug));
        tagRepository.saveAndFlush(tag);
        return new TagDto(tag.getId(), tag.getName(), tag.getSlug(), 0);
    }

    @Transactional
    public TagDto update(Long id, TagRequest request) {
        Tag tag = tagRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "标签不存在"));
        String name = request.name().trim();
        if (tagRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ApiException(HttpStatus.CONFLICT, "该标签名称已存在");
        }
        tag.setName(name);
        if (request.slug() != null && !request.slug().isBlank()) {
            String slug = SlugUtils.slugify(request.slug());
            if (slug.isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "标签标识格式不正确");
            }
            if (tagRepository.existsBySlugAndIdNot(slug, id)) {
                throw new ApiException(HttpStatus.CONFLICT, "该标签标识已被使用");
            }
            tag.setSlug(slug);
        }
        tagRepository.saveAndFlush(tag);
        return new TagDto(tag.getId(), tag.getName(), tag.getSlug(), articleRepository.countByTagsId(id));
    }

    @Transactional
    public void delete(Long id) {
        Tag tag = tagRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "标签不存在"));
        if (articleRepository.countByTagsId(id) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "该标签仍被文章使用，请先在文章中移除它");
        }
        tagRepository.delete(tag);
    }
}
