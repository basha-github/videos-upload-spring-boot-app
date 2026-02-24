package com.stream.app.services;


import com.stream.app.entities.Video;
import com.stream.app.response.VideoResponse;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;

import org.springframework.core.io.Resource;


public interface VideoService {

    //save  video
    Video save(Video video, MultipartFile file);


    // get video by  id
    Video get(String videoId);


    // get video by title

    Video getByTitle(String title);

    List<Video> getAll();


    //video processing
    String processVideo(String videoId);
    
    
    Resource loadFileAsResource(String fileName);
    
    String storeFile(MultipartFile file);


    VideoResponse getAllBySubjectName(String subjectName);


	Video getVideoById(String videoId);


}
