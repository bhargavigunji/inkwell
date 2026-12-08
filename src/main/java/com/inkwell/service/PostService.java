package com.inkwell.service;

import com.inkwell.dto.LikeResponseDTO;
import com.inkwell.dto.PostRequestDTO;
import com.inkwell.dto.PostResponseDTO;
import com.inkwell.entity.Post;
import com.inkwell.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface PostService {
    PostResponseDTO createPost(PostRequestDTO request);
    Page<PostResponseDTO> getAllPosts(Pageable pageable);
    PostResponseDTO getPostById(Long id);
    PostResponseDTO updatePost(Long id, PostRequestDTO request);
    void deletePost(Long id);
    Page<PostResponseDTO> getPostsByUser(Long userId, Pageable pageable);
    Page<PostResponseDTO> getPostsByCategory(Long categoryId, Pageable pageable);
    LikeResponseDTO toggleLike(Long postId);
    Page<PostResponseDTO> getLikedPosts(Pageable pageable);


}
