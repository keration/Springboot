package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.reading_online.mapper.FileStorageMapper;
import org.example.reading_online.model.pojo.FileStorage;
import org.example.reading_online.service.FileStorageService;
import org.springframework.stereotype.Service;

@Service
public class FileStorageServiceImpl extends ServiceImpl<FileStorageMapper, FileStorage> implements FileStorageService {

}