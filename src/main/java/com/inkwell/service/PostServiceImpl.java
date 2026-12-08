package com.inkwell.service;

import com.inkwell.dto.LikeResponseDTO;
import com.inkwell.dto.PostRequestDTO;
import com.inkwell.dto.PostResponseDTO;
import com.inkwell.entity.*;
import com.inkwell.exception.ForbiddenException;
import com.inkwell.exception.ResourceNotFoundException;
import com.inkwell.repo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import com.inkwell.util.CurrentUserProvider;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class PostServiceImpl implements PostService {

    @Autowired
    PostRepo postRepo;

    @Autowired
    UserRepo userRepo;

    @Autowired
    CategoryRepo categoryRepo;

    @Autowired
    TagRepo tagRepo;

    @Autowired
    CurrentUserProvider currentUserProvider;

    @Autowired
    PostLikeRepo postLikeRepo;


    @Override
    public PostResponseDTO createPost(PostRequestDTO request) {

        User author = currentUserProvider.getCurrentUser();



        Category category =categoryRepo.findById(request.getCategoryId()).orElseThrow(()-> new ResourceNotFoundException("Category not found"));

        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setCoverImage(request.getCoverImage());
        post.setAuthor(author);
        post.setLikes(0);
        post.setCategory(category);


        List<Long> tagIds = request.getTagIds()==null? List.of() : request.getTagIds();
        List<Tag> tags = tagIds.stream()
                .map(tagId -> tagRepo.findById(tagId)
                        .orElseThrow(() -> new ResourceNotFoundException("Tag not found")))
                .collect(Collectors.toList());

        post.setTags(tags);


       Post saved = postRepo.save(post);
        return PostResponseDTO.fromPost(saved);
    }


    @Override
    public Page<PostResponseDTO> getAllPosts(Pageable pageable) {
        return postRepo.findAll(pageable).map(PostResponseDTO::fromPost);
    }

    @Override
    public PostResponseDTO getPostById(Long id) {
        Post post= postRepo.findById(id).orElseThrow(()-> new ResourceNotFoundException("Post not found"));
        return PostResponseDTO.fromPost(post);
    }

    @Override
    public PostResponseDTO updatePost(Long id, PostRequestDTO request) {
        Post existingPost =postRepo.findById(id).orElseThrow(()-> new ResourceNotFoundException("Post not found"));
        if(!existingPost.getAuthor().getId().equals(currentUserProvider.getCurrentUser().getId())){
            throw new ForbiddenException("You can only edit your own posts");
        }
        existingPost.setTitle(request.getTitle());
        existingPost.setContent(request.getContent());
        existingPost.setCoverImage(request.getCoverImage());


            Category category = categoryRepo.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            existingPost.setCategory(category);

            List<Long> tagIds = request.getTagIds()== null? List.of() : request.getTagIds();
            List<Tag> tags = tagIds.stream()
                    .map(tag->tagRepo.findById(tag)
                            .orElseThrow(()-> new ResourceNotFoundException("Tag not found"))).collect(Collectors.toList());

            existingPost.setTags(tags);


            Post saved= postRepo.save(existingPost);
            return PostResponseDTO.fromPost(saved);




    }


    @Transactional
    @Override
    public void deletePost(Long id) {



        Post existingPost =postRepo.findById(id).orElseThrow(()-> new ResourceNotFoundException("Post not found"));

        User currentUser = currentUserProvider.getCurrentUser();
        boolean isOwner = existingPost.getAuthor().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole()== Role.ADMIN;

        if(!isOwner && !isAdmin){
            throw new ForbiddenException("You can only delete your own posts");
        }

        postLikeRepo.deleteByPost(existingPost);
        postRepo.delete(existingPost);





    }

    @Override
    public Page<PostResponseDTO> getPostsByUser(Long userId, Pageable pageable) {

       User existingUser=  userRepo.findById(userId).orElseThrow(()-> new ResourceNotFoundException("User not found"));

        return postRepo.findByAuthor(existingUser, pageable).map(PostResponseDTO::fromPost);

    }

    @Override
    public Page<PostResponseDTO> getPostsByCategory(Long categoryId, Pageable pageable) {
        Category existingCategory = categoryRepo.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("Category not found"));


        return postRepo.findByCategory(existingCategory, pageable).
                map(PostResponseDTO::fromPost);

    }

    @Override
    @Transactional
    public LikeResponseDTO toggleLike(Long postId) {
        Post existingPost = postRepo.findById(postId).orElseThrow(()-> new ResourceNotFoundException("Post not found"));

        User currentUser = currentUserProvider.getCurrentUser();

        Optional<PostLike> existingLike = postLikeRepo.findByPostAndUser(existingPost, currentUser);

        int currentLikes = existingPost.getLikes()==null? 0:existingPost.getLikes();

        boolean liked;


        if(existingLike.isPresent()){
            postLikeRepo.delete(existingLike.get());
            existingPost.setLikes(Math.max(0, currentLikes-1));
            liked = false;
        }else{
            PostLike newLike = new PostLike();
            newLike.setPost(existingPost);
            newLike.setUser(currentUser);
            postLikeRepo.save(newLike);
            existingPost.setLikes(currentLikes+1);
            liked =true;
        }
        postRepo.save(existingPost);
        return  new LikeResponseDTO(existingPost.getId(), liked, existingPost.getLikes());

    }

    @Transactional
    @Override
    public Page<PostResponseDTO> getLikedPosts(Pageable pageable) {

        User existingUser = currentUserProvider.getCurrentUser();

        return  postLikeRepo.findByUser(existingUser, pageable).map(postLike -> PostResponseDTO.fromPost(postLike.getPost()));

    }



}
