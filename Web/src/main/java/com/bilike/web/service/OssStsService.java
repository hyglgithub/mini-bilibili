package com.bilike.web.service;

import com.bilike.common.utils.Result;
import com.bilike.model.dto.GetOssStsParam;
import org.springframework.stereotype.Service;

@Service
public interface OssStsService {

    Result getOssStsImage(Long userId, GetOssStsParam getOssStsParam);

    Result getOssStsVideo(Long userId, String suffix);

    boolean checkFile(Long userId, String fileName);

    void FinishFileUpload(Long userId, String fileName);
}
