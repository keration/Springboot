package org.example.reading_online.service;

import org.example.reading_online.model.dto.author.AuthorCreateDTO;
import org.example.reading_online.model.dto.author.AuthorDTO;
import org.example.reading_online.model.dto.author.AuthorUpdateDTO;
import org.example.reading_online.model.pojo.Author;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface AuthorService extends IService<Author> {
    List<AuthorDTO> getAllAuthors();
    AuthorDTO createAuthor(AuthorCreateDTO dto);
    AuthorDTO updateAuthor(Long id, AuthorUpdateDTO dto);
    void deleteAuthor(Long id);

    List<Long> getAuthorIdsByName(String name);
}
