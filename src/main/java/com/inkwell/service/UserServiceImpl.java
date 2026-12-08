package com.inkwell.service;


import com.inkwell.dto.UserResponseDTO;
import com.inkwell.entity.Post;
import com.inkwell.entity.PostLike;
import com.inkwell.entity.Role;
import com.inkwell.entity.User;
import com.inkwell.exception.ForbiddenException;
import com.inkwell.exception.ResourceNotFoundException;
import com.inkwell.repo.CommentRepo;
import com.inkwell.repo.PostLikeRepo;
import com.inkwell.repo.PostRepo;
import com.inkwell.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.inkwell.util.CurrentUserProvider;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService{
    @Autowired
    UserRepo userRepo;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    CurrentUserProvider currentUserProvider;

    @Autowired
    PostLikeRepo postLikeRepo;

    @Autowired
    PostRepo postRepo;

    @Autowired
    CommentRepo commentRepo;

    @Override
    public User registerUser(User user) {
        long userCount =userRepo.count();
        if(userCount==0){
            user.setRole(Role.ADMIN);

        }else {
            user.setRole(Role.AUTHOR);

        }
        return userRepo.save(user);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {



      return userRepo.findAll().stream().map(UserResponseDTO::fromUser).collect(Collectors.toList());

    }

    @Override
    public UserResponseDTO getUserById(Long id) {

        User currentUser = currentUserProvider.getCurrentUser();


        if(currentUser.getRole() !=Role.ADMIN && !currentUser.getId().equals(id)){
            throw new ForbiddenException("Access Denied");

        }
        User user = userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return UserResponseDTO.fromUser(user);
    }

    @Override
    public UserResponseDTO updateUser(Long id, User user) {
        User currentUser = currentUserProvider.getCurrentUser();

        if(!currentUser.getId().equals(id)){
            throw new ForbiddenException("You can only update your own profile");
        }

        currentUser.setUsername(user.getUsername());

        currentUser.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser =  userRepo.save(currentUser);

        return UserResponseDTO.fromUser(savedUser);
    }

    @Transactional
    @Override
    public void deleteUser(Long id) {

        User existingUser =userRepo.findById(id).orElseThrow(()-> new ResourceNotFoundException("User not found"));

        if(existingUser.getRole()== Role.ADMIN){
            throw new ForbiddenException("Admin cannot be deleted");
        }

        // 1. Likes this user gave: fix counters, then delete the rows
        List<PostLike> likes = postLikeRepo.findAllByUser(existingUser);
        for(PostLike like:likes){
            Post likedPost = like.getPost();
            int current = likedPost.getLikes()==null ? 0: likedPost.getLikes();
            likedPost.setLikes(Math.max(0,current-1));
            postRepo.save(likedPost);
        }

        postLikeRepo.deleteByUser(existingUser);

        // 2. Comments this user wrote (on any post)
        commentRepo.deleteByAuthor(existingUser);

        // 3. Posts this user wrote: remove their likes first, then the post
        //    (the post's comments are removed by the cascade you added earlier)
        List<Post> posts = postRepo.findAllByAuthor(existingUser);
        for(Post post:posts){
            postLikeRepo.deleteByPost(post);
            postRepo.delete(post);
        }


        //4 Finally deleting user
        userRepo.delete(existingUser);

    }

    public User getUserByEmail(String email){
        return userRepo.findByEmail(email).orElseThrow(()-> new ResourceNotFoundException("User not found"));
    }


}
