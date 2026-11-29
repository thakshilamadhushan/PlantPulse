package com.example.plantpulse;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import android.net.Uri;

import android.graphics.drawable.ColorDrawable;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.view.WindowManager;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

public class CommunityAdapter extends
        RecyclerView.Adapter<CommunityAdapter.PostViewHolder> {

    private final Context context;

    private final List<CommunityPost> posts =
            new ArrayList<>();

    public interface PostActionListener {
        void onDelete(CommunityPost post);
    }

    private final PostActionListener listener;

    public CommunityAdapter(
            Context context,
            PostActionListener listener) {

        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_community_post,
                        parent,
                        false
                );

        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PostViewHolder holder,
            int position) {

        CommunityPost post = posts.get(position);

        holder.userName.setText(post.userName);
        holder.avatar.setText(post.initials);
        holder.time.setText(post.time);
        holder.description.setText(post.description);

        holder.likeCount.setText(
                String.valueOf(post.likes)
        );

        holder.commentCount.setText(
                String.valueOf(post.localComments.size())
        );

        // Reset recycled image view

        holder.image.setImageDrawable(null);

        holder.image.setVisibility(View.GONE);

        // Display user-selected image

        if (post.getImageUri() != null
                && !post.getImageUri().isEmpty()) {

            try {

                holder.image.setImageURI(
                        Uri.parse(post.getImageUri())
                );

                if (holder.image.getDrawable() != null) {

                    holder.image.setVisibility(View.VISIBLE);

                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Display predefined drawable image

        if (holder.image.getDrawable() == null
                && post.image != 0) {

            holder.image.setImageResource(post.image);

            holder.image.setVisibility(View.VISIBLE);

        }

        updateLikeIcon(holder, post);
        updateBookmarkIcon(holder, post);

        // Like Button

        holder.like.setOnClickListener(v -> {

            post.liked = !post.liked;

            if (post.liked) {
                post.likes++;
            } else {
                post.likes--;
            }

            holder.likeCount.setText(
                    String.valueOf(post.likes)
            );

            updateLikeIcon(holder, post);
        });

        // Bookmark Button

        holder.bookmark.setOnClickListener(v -> {

            post.bookmarked = !post.bookmarked;

            updateBookmarkIcon(holder, post);

            Toast.makeText(
                    context,
                    post.bookmarked
                            ? "Post saved"
                            : "Post removed from saved",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Open comments using comment icon

        holder.comment.setOnClickListener(v ->
                showCommentDialog(post)
        );

        // Open comments using comment count

        holder.commentCount.setOnClickListener(v ->
                showCommentDialog(post)
        );

        // More Options

        holder.more.setOnClickListener(v ->
                showPostOptions(v, post)
        );
    }

    private void updateLikeIcon(
            PostViewHolder holder,
            CommunityPost post) {

        holder.like.setImageResource(
                post.liked
                        ? R.drawable.ic_heart_filled
                        : R.drawable.ic_heart_outline
        );

        holder.like.setColorFilter(
                Color.parseColor("#F04444")
        );

        holder.like.setContentDescription(
                post.liked ? "Unlike post" : "Like post"
        );
    }

    private void updateBookmarkIcon(
            PostViewHolder holder,
            CommunityPost post) {

        holder.bookmark.setImageResource(
                post.bookmarked
                        ? R.drawable.ic_bookmark_filled
                        : R.drawable.ic_bookmark
        );

        holder.bookmark.setColorFilter(
                Color.parseColor(
                        post.bookmarked
                                ? "#279900"
                                : "#17251C"
                )
        );

        holder.bookmark.setContentDescription(
                post.bookmarked
                        ? "Remove saved post"
                        : "Save post"
        );
    }


    private void showCommentDialog(CommunityPost post) {

        BottomSheetDialog dialog =
                new BottomSheetDialog(context);

        View sheetView = LayoutInflater.from(context)
                .inflate(
                        R.layout.bottom_sheet_comments,
                        null
                );

        dialog.setContentView(sheetView);

        // Initialize views

        TextView commentsTitle = sheetView.findViewById(
                R.id.commentsTitle
        );

        TextView emptyText = sheetView.findViewById(
                R.id.commentsEmptyText
        );

        LinearLayout commentsContainer =
                sheetView.findViewById(
                        R.id.commentsContainer
                );

        EditText inputComment = sheetView.findViewById(
                R.id.inputComment
        );

        ScrollView scrollView = sheetView.findViewById(
                R.id.commentsScrollView
        );

        View sendButton = sheetView.findViewById(
                R.id.btnSendComment
        );

        // Display existing comments

        renderComments(
                post,
                commentsContainer,
                emptyText,
                commentsTitle
        );

        // Close bottom sheet

        sheetView.findViewById(R.id.btnCloseComments)
                .setOnClickListener(v -> dialog.dismiss());

        // Send new comment

        sendButton.setOnClickListener(v -> {

            String message = inputComment.getText()
                    .toString()
                    .trim();

            if (message.isEmpty()) {

                inputComment.setError(
                        "Enter a comment"
                );

                return;
            }

            // Create comment

            CommunityComment newComment =
                    new CommunityComment(
                            "You",
                            "Y",
                            message,
                            "Just now"
                    );

            // Add comment to selected post

            post.localComments.add(newComment);

            post.comments = post.localComments.size();

            // Refresh comments bottom sheet

            renderComments(
                    post,
                    commentsContainer,
                    emptyText,
                    commentsTitle
            );

            // Refresh community post comment count

            int position = posts.indexOf(post);

            if (position != -1) {
                notifyItemChanged(position);
            }

            // Clear input

            inputComment.setText("");

            // Scroll to newest comment

            scrollView.post(() ->
                    scrollView.fullScroll(
                            View.FOCUS_DOWN
                    )
            );
        });

        // Configure bottom sheet appearance

        dialog.setOnShowListener(d -> {

            View bottomSheet = dialog.findViewById(
                    com.google.android.material.R.id
                            .design_bottom_sheet
            );

            if (bottomSheet != null) {

                bottomSheet.setBackground(
                        new ColorDrawable(
                                Color.TRANSPARENT
                        )
                );

                ViewGroup.LayoutParams params =
                        bottomSheet.getLayoutParams();

                params.height = (int) (
                        context.getResources()
                                .getDisplayMetrics()
                                .heightPixels * 0.75
                );

                bottomSheet.setLayoutParams(params);

                BottomSheetBehavior<View> behavior =
                        BottomSheetBehavior.from(
                                bottomSheet
                        );

                behavior.setSkipCollapsed(true);

                behavior.setState(
                        BottomSheetBehavior.STATE_EXPANDED
                );
            }
        });

        if (dialog.getWindow() != null) {

            dialog.getWindow().setSoftInputMode(
                    WindowManager.LayoutParams
                            .SOFT_INPUT_ADJUST_RESIZE
            );
        }

        dialog.show();
    }

    private void renderComments(
            CommunityPost post,
            LinearLayout container,
            TextView emptyText,
            TextView title) {

        container.removeAllViews();

        title.setText(
                "Comments (" + post.localComments.size() + ")"
        );

        if (post.localComments.isEmpty()) {

            emptyText.setVisibility(View.VISIBLE);

            return;
        }

        emptyText.setVisibility(View.GONE);

        for (CommunityComment comment : post.localComments) {

            View commentView = LayoutInflater.from(context)
                    .inflate(
                            R.layout.item_community_comment,
                            container,
                            false
                    );

            TextView avatar = commentView.findViewById(
                    R.id.commentAvatar
            );

            TextView userName = commentView.findViewById(
                    R.id.commentUserName
            );

            TextView time = commentView.findViewById(
                    R.id.commentTime
            );

            TextView message = commentView.findViewById(
                    R.id.commentMessage
            );

            avatar.setText(comment.initials);

            userName.setText(comment.userName);

            time.setText(comment.time);

            message.setText(comment.message);

            container.addView(commentView);
        }
    }


    private void showPostOptions(
            View anchor,
            CommunityPost post) {

        PopupMenu menu = new PopupMenu(
                context, anchor
        );

        menu.getMenu().add("Save / Unsave");

        if (post.myPost) {
            menu.getMenu().add("Delete Post");
        }

        menu.setOnMenuItemClickListener(item -> {

            String action =
                    item.getTitle().toString();

            if (action.equals("Save / Unsave")) {

                post.bookmarked = !post.bookmarked;

                notifyDataSetChanged();

                return true;
            }

            if (action.equals("Delete Post")) {

                new AlertDialog.Builder(context)

                        .setTitle("Delete Post")

                        .setMessage(
                                "Do you want to delete this post?"
                        )

                        .setPositiveButton(
                                "Delete",
                                (dialog, which) ->
                                        listener.onDelete(post)
                        )

                        .setNegativeButton("Cancel", null)

                        .show();

                return true;
            }

            return false;
        });

        menu.show();
    }

    public void updateList(
            List<CommunityPost> newPosts) {

        posts.clear();
        posts.addAll(newPosts);

        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    public static class PostViewHolder
            extends RecyclerView.ViewHolder {

        TextView avatar;
        TextView userName;
        TextView time;
        TextView description;
        TextView likeCount;
        TextView commentCount;

        ImageView image;
        ImageView like;
        ImageView comment;
        ImageView bookmark;
        ImageView more;

        public PostViewHolder(
                @NonNull View itemView) {

            super(itemView);

            avatar = itemView.findViewById(
                    R.id.postAvatar
            );

            userName = itemView.findViewById(
                    R.id.postUserName
            );

            time = itemView.findViewById(
                    R.id.postTime
            );

            description = itemView.findViewById(
                    R.id.postDescription
            );

            image = itemView.findViewById(
                    R.id.postImage
            );

            like = itemView.findViewById(
                    R.id.postLike
            );

            likeCount = itemView.findViewById(
                    R.id.postLikeCount
            );

            comment = itemView.findViewById(
                    R.id.postComment
            );

            commentCount = itemView.findViewById(
                    R.id.postCommentCount
            );

            bookmark = itemView.findViewById(
                    R.id.postBookmark
            );

            more = itemView.findViewById(
                    R.id.postMore
            );
        }
    }
}