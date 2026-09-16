package com.sportsly.sportsly_backend.service;

import com.sportsly.sportsly_backend.dto.CreatePostRequestDTO;
import com.sportsly.sportsly_backend.dto.PostResponseDTO;
import com.sportsly.sportsly_backend.entity.Post;
import com.sportsly.sportsly_backend.entity.PostLike;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.PostLikeRepository;
import com.sportsly.sportsly_backend.repository.PostRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private PostLikeRepository postLikeRepository;

    @Autowired
    private UserRepository userRepository;

    // Retrieves the latest posts to display on the user feed, checking if the current user has liked them
    public List<PostResponseDTO> getFeed(Long currentUserId) {
        User currentUser = currentUserId != null ? userRepository.findById(currentUserId).orElse(null) : null;
        
        List<Post> posts = postRepository.findAllByOrderByCreatedAtDesc();
        
        return posts.stream().map(post -> {
            boolean hasLiked = false;
            if (currentUser != null) {
                hasLiked = postLikeRepository.existsByUserAndPost(currentUser, post);
            }
            
            long likesCount = postLikeRepository.countByPost(post);
            
            String caption = post.getContent();
            if (post.getPostType() != null) {
                switch (post.getPostType()) {
                    case ARTICLE:
                        caption = "📝 Article: " + post.getContent();
                        break;
                    case TOURNAMENT:
                        caption = "🏆 New Tournament: " + post.getTournamentName() + "\n\n" + post.getContent();
                        break;
                    default:
                        break;
                }
            }

            List<com.sportsly.sportsly_backend.dto.CommentDTO> commentsList = post.getComments().stream().map(comment -> 
                com.sportsly.sportsly_backend.dto.CommentDTO.builder()
                        .id(comment.getId())
                        .name(comment.getUser().getFullName() != null ? comment.getUser().getFullName() : comment.getUser().getUsername())
                        .avatar(comment.getUser().getAvatarUrl())
                        .text(comment.getContent())
                        .build()
            ).collect(Collectors.toList());

            return PostResponseDTO.builder()
                    .id(post.getId())
                    .img(post.getImageUrl())
                    .avatar(post.getUser().getAvatarUrl())
                    .name(post.getUser().getFullName() != null ? post.getUser().getFullName() : post.getUser().getUsername())
                    .verified(post.getUser().isVerified())
                    .caption(caption)
                    .likes(likesCount)
                    .hasLiked(hasLiked)
                    .commentsList(commentsList)
                    .build();
        }).collect(Collectors.toList());
    }

    // Creates a new post for a user (Text, Photo, Article, or Tournament)
    public PostResponseDTO createPost(CreatePostRequestDTO request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = Post.builder()
                .user(user)
                .postType(request.getPostType())
                .content(request.getContent())
                .imageUrl(request.getImageUrl())
                .tournamentName(request.getTournamentName())
                .build();

        post = postRepository.save(post);

        return PostResponseDTO.builder()
                .id(post.getId())
                .img(post.getImageUrl())
                .avatar(post.getUser().getAvatarUrl())
                .name(post.getUser().getFullName() != null ? post.getUser().getFullName() : post.getUser().getUsername())
                .verified(post.getUser().isVerified())
                .caption(post.getContent())
                .likes(0)
                .hasLiked(false)
                .build();
    }

    // Toggles the like status of a user on a specific post (likes if unliked, unlikes if liked)
    public void toggleLike(Long postId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        postLikeRepository.findByUserAndPost(user, post).ifPresentOrElse(
                postLikeRepository::delete,
                () -> {
                    PostLike newLike = PostLike.builder().user(user).post(post).build();
                    postLikeRepository.save(newLike);
                }
        );
    }

    // Adds a comment to a specific post
    public void addComment(Long postId, Long userId, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        
        com.sportsly.sportsly_backend.entity.Comment comment = com.sportsly.sportsly_backend.entity.Comment.builder()
                .post(post)
                .user(user)
                .content(content)
                .build();
                
        post.getComments().add(comment);
        postRepository.save(post);
    }
}
