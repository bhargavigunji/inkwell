package com.inkwell.repo;

import com.inkwell.entity.Post;
import com.inkwell.entity.PostLike;
import com.inkwell.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostLikeRepo extends JpaRepository<PostLike, Long> {
    Optional<PostLike> findByPostAndUser(Post post, User user);
    Page<PostLike> findByUser(User user, Pageable pageable);
    void deleteByPost(Post post);
    void deleteByUser(User user);
    List<PostLike>findAllByUser(User user);

}
