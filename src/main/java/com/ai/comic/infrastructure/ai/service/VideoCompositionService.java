package com.ai.comic.infrastructure.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class VideoCompositionService {
    
    private final String ffmpegPath;
    private final String outputFormat;
    private final int fps;
    
    public VideoCompositionService(
            @Value("${ai.services.video-composition.ffmpeg-path:/usr/local/bin/ffmpeg}") String ffmpegPath,
            @Value("${ai.services.video-composition.output-format:mp4}") String outputFormat,
            @Value("${ai.services.video-composition.fps:24}") int fps) {
        this.ffmpegPath = ffmpegPath;
        this.outputFormat = outputFormat;
        this.fps = fps;
    }
    
    /**
     * 合成视频
     * @param animationUrls 动画文件路径列表
     * @param audioUrls 音频文件路径列表
     * @param outputPath 输出视频路径
     * @return 输出视频路径
     */
    public String composeVideo(List<String> animationUrls, List<String> audioUrls, String outputPath) {
        try {
            log.info("Composing video with {} animations and {} audio files", 
                    animationUrls.size(), audioUrls.size());
            
            // 创建临时文件列表
            Path tempDir = Files.createTempDirectory("video_composition");
            Path fileListPath = tempDir.resolve("file_list.txt");
            
            // 生成文件列表
            List<String> fileList = new ArrayList<>();
            for (int i = 0; i < animationUrls.size(); i++) {
                String animationPath = animationUrls.get(i);
                String audioPath = i < audioUrls.size() ? audioUrls.get(i) : null;
                
                // 如果动画和音频都存在，先合并单个片段
                if (audioPath != null && Files.exists(Paths.get(audioPath))) {
                    String segmentPath = tempDir.resolve("segment_" + i + "." + outputFormat).toString();
                    mergeVideoAndAudio(animationPath, audioPath, segmentPath);
                    fileList.add("file '" + segmentPath + "'");
                } else {
                    fileList.add("file '" + animationPath + "'");
                }
            }
            
            Files.write(fileListPath, fileList);
            
            // 使用FFmpeg合并所有片段
            concatVideos(fileListPath.toString(), outputPath);
            
            // 清理临时文件
            deleteDirectory(tempDir.toFile());
            
            log.info("Video composed successfully: {}", outputPath);
            return outputPath;
        } catch (Exception e) {
            log.error("Failed to compose video", e);
            throw new RuntimeException("视频合成失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 合并单个视频和音频
     */
    private void mergeVideoAndAudio(String videoPath, String audioPath, String outputPath) throws Exception {
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-i");
        command.add(videoPath);
        command.add("-i");
        command.add(audioPath);
        command.add("-c:v");
        command.add("copy");
        command.add("-c:a");
        command.add("aac");
        command.add("-shortest");
        command.add("-y");
        command.add(outputPath);
        
        executeCommand(command);
    }
    
    /**
     * 连接多个视频文件
     */
    private void concatVideos(String fileListPath, String outputPath) throws Exception {
        List<String> command = new ArrayList<>();
        command.add(ffmpegPath);
        command.add("-f");
        command.add("concat");
        command.add("-safe");
        command.add("0");
        command.add("-i");
        command.add(fileListPath);
        command.add("-c");
        command.add("copy");
        command.add("-y");
        command.add(outputPath);
        
        executeCommand(command);
    }
    
    /**
     * 执行FFmpeg命令
     */
    private void executeCommand(List<String> command) throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);
        
        Process process = processBuilder.start();
        
        // 读取输出
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                log.debug("FFmpeg: {}", line);
            }
        }
        
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("FFmpeg执行失败，退出码: " + exitCode);
        }
    }
    
    /**
     * 删除目录
     */
    private void deleteDirectory(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }
}
