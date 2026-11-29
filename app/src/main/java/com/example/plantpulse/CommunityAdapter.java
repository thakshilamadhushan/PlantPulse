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
                String.valueOf(post.comments)
        );

        // Display image if available

        if (post.image != 0) {

            holder.image.setVisibility(View.VISIBLE);
            holder.image.setImageResource(post.image);

        } else {

            holder.image.setVisibility(View.GONE);
            holder.image.setImageDrawable(null);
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

        // Comment Button

        holder.comment.setOnClickListener(v ->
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

    private void showCommentDialog(
            CommunityPost post) {

        EditText input = new EditText(context);

        input.setHint("Write a comment...");

        StringBuilder existing = new StringBuilder();

        for (String comment : post.localComments) {

            existing.append("You: ")
                    .append(comment)
                    .append("\n\n");
        }

        AlertDialog dialog =
                new AlertDialog.Builder(context)

                        .setTitle("Comments")

                        .setMessage(
                                existing.length() == 0
                                        ? "Add a comment to this post."
                                        : existing.toString()
                        )

                        .setView(input)

                        .setPositiveButton("Send", null)

                        .setNegativeButton("Cancel", null)

                        .create();

        dialog.show();

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener(v -> {

            String text = input.getText()
                    .toString().trim();

            if (text.isEmpty()) {

                input.setError("Enter a comment");
                return;
            }

            post.localComments.add(text);
            post.comments++;

            notifyDataSetChanged();

            dialog.dismiss();

            Toast.makeText(
                    context,
                    "Comment added",
                    Toast.LENGTH_SHORT
            ).show();
        });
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