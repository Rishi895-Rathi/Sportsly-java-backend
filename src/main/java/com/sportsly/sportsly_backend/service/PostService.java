package com.sportsly.sportsly_backend.service;

import com.sportsly.sportsly_backend.dto.CommentDTO;
import com.sportsly.sportsly_backend.dto.CreatePostRequestDTO;
import com.sportsly.sportsly_backend.dto.PostResponseDTO;
import com.sportsly.sportsly_backend.entity.Comment;
import com.sportsly.sportsly_backend.entity.Notification;
import com.sportsly.sportsly_backend.entity.Post;
import com.sportsly.sportsly_backend.entity.PostLike;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.enums.NotificationType;
import com.sportsly.sportsly_backend.repository.NotificationRepository;
import com.sportsly.sportsly_backend.repository.PostLikeRepository;
import com.sportsly.sportsly_backend.repository.PostRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class PostService {

    private static final Pattern MENTION_PATTERN = Pattern.compile("@([a-zA-Z0-9_]+)");

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private PostLikeRepository postLikeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    // Parses @username mentions in post or comment text and creates notifications for mentioned users
    private void notifyMentions(String text, User actor, Long postId, String source) {
        if (text == null || text.isBlank()) {
            return;
        }
        Matcher matcher = MENTION_PATTERN.matcher(text);
        Set<String> usernames = new HashSet<>();
        while (matcher.find()) {
            usernames.add(matcher.group(1));
        }
        String message = "post".equals(source) ? "mentioned you in a post." : "mentioned you in a comment.";
        for (String username : usernames) {
            userRepository.findByUsernameIgnoreCase(username).ifPresent(targetUser -> {
                if (!targetUser.getId().equals(actor.getId())) {
                    notificationRepository.save(Notification.builder()
                            .user(targetUser)
                            .actor(actor)
                            .type(NotificationType.COMMENT)
                            .entityId(String.valueOf(postId))
                            .message(message)
                            .build());
                }
            });
        }
    }

    // Maps a Post entity to a PostResponseDTO with like status and comment list
    private PostResponseDTO mapToPostResponseDTO(Post post, User currentUser) {
        boolean hasLiked = currentUser != null && postLikeRepository.existsByUserAndPost(currentUser, post);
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

        List<CommentDTO> commentsList = post.getComments().stream().map(comment ->
                CommentDTO.builder()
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
                .verified(Boolean.TRUE.equals(post.getUser().getIsVerified()))
                .caption(caption)
                .likes(likesCount)
                .hasLiked(hasLiked)
                .commentsList(commentsList)
                .build();
    }

    // Retrieves the latest 30 posts to display on the user feed, checking if the current user has liked them
    public List<PostResponseDTO> getFeed(Long currentUserId) {
        User currentUser = currentUserId != null ? userRepository.findById(currentUserId).orElse(null) : null;
        List<Post> posts = postRepository.findTop30ByOrderByCreatedAtDesc();
        return posts.stream()
                .map(post -> mapToPostResponseDTO(post, currentUser))
                .collect(Collectors.toList());
    }

    // Retrieves all posts created by a user identified by numeric ID or username
    public List<PostResponseDTO> getUserPosts(String userIdOrUsername, Long currentUserId) {
        if (userIdOrUsername == null || userIdOrUsername.isBlank()) {
            return List.of();
        }
        String cleanKey = userIdOrUsername.startsWith("@") ? userIdOrUsername.substring(1) : userIdOrUsername;
        User targetUser = null;
        try {
            Long id = Long.parseLong(cleanKey);
            targetUser = userRepository.findById(id).orElse(null);
        } catch (NumberFormatException ignored) {
            targetUser = userRepository.findByUsernameIgnoreCase(cleanKey).orElse(null);
        }
        if (targetUser == null) {
            return List.of();
        }
        User currentUser = currentUserId != null ? userRepository.findById(currentUserId).orElse(null) : null;
        return postRepository.findByUserOrderByCreatedAtDesc(targetUser).stream()
                .map(post -> mapToPostResponseDTO(post, currentUser))
                .collect(Collectors.toList());
    }

    // Creates a new post for the authenticated user and dispatches mention notifications if applicable
    public PostResponseDTO createPost(Long userId, CreatePostRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = Post.builder()
                .user(user)
                .postType(request.getPostType())
                .content(request.getContent())
                .imageUrl(request.getImageUrl())
                .tournamentName(request.getTournamentName())
                .build();

        post = postRepository.save(post);
        notifyMentions(request.getContent(), user, post.getId(), "post");

        return PostResponseDTO.builder()
                .id(post.getId())
                .img(post.getImageUrl())
                .avatar(post.getUser().getAvatarUrl())
                .name(post.getUser().getFullName() != null ? post.getUser().getFullName() : post.getUser().getUsername())
                .verified(Boolean.TRUE.equals(post.getUser().getIsVerified()))
                .caption(post.getContent())
                .likes(0)
                .hasLiked(false)
                .build();
    }

    // Toggles the like status of a user on a specific post and notifies the post author when liked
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
                    if (!post.getUser().getId().equals(user.getId())) {
                        notificationRepository.save(Notification.builder()
                                .user(post.getUser())
                                .actor(user)
                                .type(NotificationType.LIKE)
                                .entityId(String.valueOf(postId))
                                .build());
                    }
                }
        );
    }

    // Adds a comment to a specific post and notifies the post author and any mentioned users
    public void addComment(Long postId, Long userId, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Comment comment = Comment.builder()
                .post(post)
                .user(user)
                .content(content)
                .build();

        post.getComments().add(comment);
        postRepository.save(post);

        if (!post.getUser().getId().equals(user.getId())) {
            notificationRepository.save(Notification.builder()
                    .user(post.getUser())
                    .actor(user)
                    .type(NotificationType.COMMENT)
                    .entityId(String.valueOf(postId))
                    .message(content)
                    .build());
        }
        notifyMentions(content, user, postId, "comment");
    }
}
