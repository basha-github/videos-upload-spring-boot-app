package com.stream.app.services.impl;

import com.stream.app.entities.Video;
import com.stream.app.exception.FileStorageException;
import com.stream.app.exception.MyFileNotFoundException;
import com.stream.app.repositories.VideoRepository;
import com.stream.app.response.VideoResponse;
import com.stream.app.services.VideoService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Service
public class VideoServiceImpl implements VideoService {

	@Value("${files.video}")
	String DIR;

	@Value("${file.video.hsl}")
	String HSL_DIR;

	private VideoRepository videoRepository;

	@Value("${file.upload-dir}")
	String IMG_DIR;

	public VideoServiceImpl(VideoRepository videoRepository) {
		this.videoRepository = videoRepository;
	}

	private Path fileStorageLocation;

	@PostConstruct
	public void init() {

		File file = new File(DIR);

		try {
			Files.createDirectories(Paths.get(HSL_DIR));
		} catch (IOException e) {
			throw new RuntimeException(e);
		}

		if (!file.exists()) {
			file.mkdir();
			System.out.println("Folder Created:");
		} else {
			System.out.println("Folder already created");
		}

		this.fileStorageLocation = Paths.get(IMG_DIR).toAbsolutePath().normalize();

		try {
			Files.createDirectories(this.fileStorageLocation);
		} catch (Exception ex) {
			throw new FileStorageException("Could not create the directory where the uploaded files will be stored.",
					ex);
		}

	}

	@Override
	public Video save(Video video, MultipartFile file) {
		// original file name

		try {

			String filename = file.getOriginalFilename();
			String contentType = file.getContentType();
			InputStream inputStream = file.getInputStream();

			// file path
			String cleanFileName = StringUtils.cleanPath(filename);

			// folder path : create

			String cleanFolder = StringUtils.cleanPath(DIR);

			// folder path with filename
			Path path = Paths.get(cleanFolder, cleanFileName);

			System.out.println(contentType);
			System.out.println(path);

			// copy file to the folder
			Files.copy(inputStream, path, StandardCopyOption.REPLACE_EXISTING);

			// video meta data

			video.setContentType(contentType);
			video.setFilePath(path.toString());
			Video savedVideo = videoRepository.save(video);
			// processing video
			processVideo(savedVideo.getVideoId());

			// delete actual video file and database entry if exception

			// metadata save
			return savedVideo;

		} catch (IOException e) {
			e.printStackTrace();
			throw new RuntimeException("Error in processing video ");
		}

	}

	@Override
	public Video get(String videoId) {
		//Video video = videoRepository.findById(videoId).orElseThrow(() -> new RuntimeException("video not found"));
		Video video = videoRepository.findById(videoId).orElse(new Video());
		
		return video;
	}

	@Override
	public Video getByTitle(String title) {
		return null;
	}

	@Override
	public List<Video> getAll() {
		
		
		return videoRepository.findAll();
	}

	@Override
	public String processVideo(String videoId) {

		Video video = this.get(videoId);
		String filePath = video.getFilePath();

		// path where to store data:
		Path videoPath = Paths.get(filePath);

//        String output360p = HSL_DIR + videoId + "/360p/";
//        String output720p = HSL_DIR + videoId + "/720p/";
//        String output1080p = HSL_DIR + videoId + "/1080p/";

		try {
//            Files.createDirectories(Paths.get(output360p));
//            Files.createDirectories(Paths.get(output720p));
//            Files.createDirectories(Paths.get(output1080p));

			// ffmpeg command
			Path outputPath = Paths.get(HSL_DIR, videoId);

			Files.createDirectories(outputPath);

			String systemSeparator = File.separator;
			String videoPathStr = videoPath.toString().replace(systemSeparator, "/");
			String outputPathStr = outputPath.toString().replace(systemSeparator, "/");

			System.out.println("videoPath----->" + videoPathStr);

			System.out.println("outputPath----->" + outputPathStr);

			String ffmpegCmd = String.format(
					"ffmpeg -i %s -c:v libx264 -c:a aac -strict -2 -f hls -hls_time 10 -hls_list_size 0 -hls_segment_filename %s/segment_%%3d.ts  %s/master.m3u8 ",
					videoPathStr, outputPathStr, outputPathStr);

//            StringBuilder ffmpegCmd = new StringBuilder();
//            ffmpegCmd.append("ffmpeg  -i ")
//                    .append(videoPath.toString())
//                    .append(" -c:v libx264 -c:a aac")
//                    .append(" ")
//                    .append("-map 0:v -map 0:a -s:v:0 640x360 -b:v:0 800k ")
//                    .append("-map 0:v -map 0:a -s:v:1 1280x720 -b:v:1 2800k ")
//                    .append("-map 0:v -map 0:a -s:v:2 1920x1080 -b:v:2 5000k ")
//                    .append("-var_stream_map \"v:0,a:0 v:1,a:0 v:2,a:0\" ")
//                    .append("-master_pl_name ").append(HSL_DIR).append(videoId).append("/master.m3u8 ")
//                    .append("-f hls -hls_time 10 -hls_list_size 0 ")
//                    .append("-hls_segment_filename \"").append(HSL_DIR).append(videoId).append("/v%v/fileSequence%d.ts\" ")
//                    .append("\"").append(HSL_DIR).append(videoId).append("/v%v/prog_index.m3u8\"");

			System.out.println(ffmpegCmd);
			// file this command
			// ProcessBuilder processBuilder = new ProcessBuilder("/bin/bash", "-c",
			// ffmpegCmd);
			ProcessBuilder processBuilder = new ProcessBuilder("cmd.exe", "/c", ffmpegCmd);
			processBuilder.inheritIO();
			Process process = processBuilder.start();
			int exit = process.waitFor();
			if (exit != 0) {
				throw new RuntimeException("video processing failed!!");
			}

			return videoId;

		} catch (IOException ex) {
			throw new RuntimeException("Video processing fail!!");
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}

	}

	public String storeFile(MultipartFile file) {
		// Normalize file name
		String fileName = StringUtils.cleanPath(file.getOriginalFilename());

		try {
			// Check if the file's name contains invalid characters
			if (fileName.contains("..")) {
				throw new FileStorageException("Sorry! Filename contains invalid path sequence " + fileName);
			}

			// Copy file to the target location (Replacing existing file with the same name)
			Path targetLocation = this.fileStorageLocation.resolve(fileName);
			Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

			return fileName;
		} catch (IOException ex) {
			throw new FileStorageException("Could not store file " + fileName + ". Please try again!", ex);
		}
	}

	public Resource loadFileAsResource(String fileName) {
		try {
			Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
			Resource resource = new UrlResource(filePath.toUri());
			if (resource.exists()) {
				return resource;
			} else {
				throw new MyFileNotFoundException("File not found " + fileName);
			}
		} catch (MalformedURLException ex) {
			throw new MyFileNotFoundException("File not found " + fileName, ex);
		}
	}

	@Override
	public VideoResponse getAllBySubjectName(String subjectName) {

		VideoResponse videoResponse = new VideoResponse();

		System.out.println("subject name---->" + subjectName);
		List<Video> videosList = videoRepository.findAll();
		List<Video> videosBySubjectList = new ArrayList<>();
		int i = 0;
		for (Video video : videosList) {

			if (video.getTitle().contains(subjectName)) {
				videosBySubjectList.add(video);
				i++;
			}
		}
		videoResponse.setPage(1);
		videoResponse.setResults(videosBySubjectList);
		System.out.println("found sunject videos---->Nos --->" + i);

		return videoResponse;
	}

	@Override
	public Video getVideoById(String videoId) {
		
		System.out.println("video id....>"+videoId);
		
		List<Video> videosList = videoRepository.findAll();

		for (Video video : videosList) {
			String temp = video.getVideoId();
			//if(temp != null && temp.length() > 0) {
				//temp = temp.substring(6);
				if (temp.contentEquals(videoId)) {
					return video;
				}
			//}
			
		}
		return null;
	}
}
