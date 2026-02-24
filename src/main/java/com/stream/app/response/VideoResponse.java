package com.stream.app.response;

import java.util.List;

import com.stream.app.entities.Video;

public class VideoResponse {
	
	
	int page;
	List<Video> results;
	public VideoResponse() {
		super();
		// TODO Auto-generated constructor stub
	}
	public VideoResponse(int page, List<Video> results) {
		super();
		this.page = page;
		this.results = results;
	}
	public int getPage() {
		return page;
	}
	public void setPage(int page) {
		this.page = page;
	}
	public List<Video> getResults() {
		return results;
	}
	public void setResults(List<Video> results) {
		this.results = results;
	}
	
	
	

}
