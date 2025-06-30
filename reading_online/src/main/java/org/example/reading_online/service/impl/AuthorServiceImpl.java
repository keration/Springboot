package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.example.reading_online.model.dto.author.AuthorCreateDTO;
import org.example.reading_online.model.dto.author.AuthorDTO;
import org.example.reading_online.model.dto.author.AuthorUpdateDTO;
import org.example.reading_online.model.pojo.Author;
import org.example.reading_online.service.AuthorService;
import org.example.reading_online.mapper.AuthorMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class AuthorServiceImpl extends ServiceImpl<AuthorMapper, Author>
        implements AuthorService {

    private final AuthorMapper authorMapper;

    @Override
    public List<AuthorDTO> getAllAuthors() {
        return lambdaQuery()
                .list()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AuthorDTO createAuthor(AuthorCreateDTO dto) {
        Author author = Author.builder()
                .name(dto.getName())
                .gender(Author.Gender.valueOf(dto.getGender()))
                .bio(dto.getBio())
                .avatarUrl(dto.getAvatarUrl())
                .build();

        save(author);
        return convertToDTO(author);
    }

    @Override
    @Transactional
    public AuthorDTO updateAuthor(Long id, AuthorUpdateDTO dto) {
        Author author = getById(id);
        if (author == null) {
            throw new RuntimeException("作者不存在");
        }

        if (StringUtils.isNotBlank(dto.getName())) {
            author.setName(dto.getName());
        }
        if (StringUtils.isNotBlank(dto.getGender())) {
            author.setGender(Author.Gender.valueOf(dto.getGender()));
        }
        if (StringUtils.isNotBlank(dto.getBio())) {
            author.setBio(dto.getBio());
        }
        if (StringUtils.isNotBlank(dto.getAvatarUrl())) {
            author.setAvatarUrl(dto.getAvatarUrl());
        }

        updateById(author);
        return convertToDTO(author);
    }

    @Override
    @Transactional
    public void deleteAuthor(Long id) {
        if (!removeById(id)) {
            throw new RuntimeException("删除作者失败，可能不存在该记录");
        }
    }

    private AuthorDTO convertToDTO(Author author) {
        return AuthorDTO.builder()
                .id(author.getId())
                .name(author.getName())
                .gender(String.valueOf(author.getGender()))
                .bio(author.getBio())
                .avatarUrl(author.getAvatarUrl())
                .build();
    }
    @Override
    public List<Long> getAuthorIdsByName(String name) {
        LambdaQueryWrapper<Author> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Author::getId)
                .like(Author::getName, name);
        return authorMapper.selectObjs(wrapper)
                .stream()
                .map(o -> Long.valueOf(o.toString()))
                .collect(Collectors.toList());
    }
}






