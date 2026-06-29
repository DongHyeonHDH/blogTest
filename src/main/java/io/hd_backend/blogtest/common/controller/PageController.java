package io.hd_backend.blogtest.common.controller;

import io.hd_backend.blogtest.post.dto.PostListResponse;
import io.hd_backend.blogtest.post.dto.PostResponse;
import io.hd_backend.blogtest.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class PageController {

    private final PostService postService;

    @GetMapping({"/", "/posts"})
    public String posts(Model model) {
        PostListResponse posts = postService.getPosts(
                PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        model.addAttribute("pageTitle", "BlogTest");
        model.addAttribute("posts", posts.items());
        model.addAttribute("hasNext", posts.hasNext());
        return "posts/list";
    }

    @GetMapping("/posts/new")
    public String newPost(Model model) {
        model.addAttribute("pageTitle", "글쓰기");
        return "posts/form";
    }

    @GetMapping("/posts/{postId}")
    public String postDetail(@PathVariable Long postId, Model model) {
        PostResponse post = postService.getPost(postId);

        model.addAttribute("pageTitle", post.title());
        model.addAttribute("post", post);
        return "posts/detail";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("pageTitle", "로그인");
        return "auth/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("pageTitle", "회원가입");
        return "auth/register";
    }
}
