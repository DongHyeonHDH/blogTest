const tokenStore = {
    get accessToken() {
        return localStorage.getItem("blogTest.accessToken");
    },
    set accessToken(value) {
        localStorage.setItem("blogTest.accessToken", value);
    },
    get refreshToken() {
        return localStorage.getItem("blogTest.refreshToken");
    },
    set refreshToken(value) {
        localStorage.setItem("blogTest.refreshToken", value);
    },
    get email() {
        return localStorage.getItem("blogTest.email");
    },
    set email(value) {
        localStorage.setItem("blogTest.email", value);
    },
    get nickname() {
        return localStorage.getItem("blogTest.nickname");
    },
    set nickname(value) {
        localStorage.setItem("blogTest.nickname", value);
    },
    clear() {
        localStorage.removeItem("blogTest.accessToken");
        localStorage.removeItem("blogTest.refreshToken");
        localStorage.removeItem("blogTest.email");
        localStorage.removeItem("blogTest.nickname");
    }
};

document.addEventListener("DOMContentLoaded", () => {
    syncAuthHeader();
    bindAuthForms();
    bindLogout();
    bindPostForm();
    bindComments();
});

function syncAuthHeader() {
    const loggedIn = Boolean(tokenStore.accessToken);

    document.querySelectorAll("[data-guest-link]").forEach((element) => {
        element.hidden = loggedIn;
    });

    document.querySelectorAll("[data-logout-button]").forEach((element) => {
        element.hidden = !loggedIn;
    });

    document.querySelectorAll("[data-user-nickname]").forEach((element) => {
        element.hidden = !loggedIn;
        element.textContent = tokenStore.nickname || tokenStore.email || "로그인됨";
    });
}

function bindAuthForms() {
    document.querySelectorAll("[data-auth-form]").forEach((form) => {
        form.addEventListener("submit", async (event) => {
            event.preventDefault();

            const mode = form.dataset.authForm;
            const message = form.querySelector("[data-form-message]");
            setMessage(message, "처리 중입니다.", false);

            const formData = new FormData(form);
            const payload = Object.fromEntries(formData.entries());
            const url = mode === "register" ? "/api/users/signup" : "/api/users/login";

            try {
                const response = await requestJson(url, {
                    method: "POST",
                    body: JSON.stringify(payload)
                });

                if (mode === "register") {
                    setMessage(message, "회원가입이 완료되었습니다. 로그인 페이지로 이동합니다.", false);
                    window.setTimeout(() => {
                        window.location.href = "/login";
                    }, 700);
                    return;
                }

                tokenStore.accessToken = response.data.accessToken;
                tokenStore.refreshToken = response.data.refreshToken;
                tokenStore.email = payload.email;
                tokenStore.nickname = response.data.nickname;
                setMessage(message, "로그인되었습니다.", false);
                syncAuthHeader();
                window.setTimeout(() => {
                    window.location.href = "/posts";
                }, 500);
            } catch (error) {
                setMessage(message, error.message, true);
            }
        });
    });
}

function bindLogout() {
    document.querySelectorAll("[data-logout-button]").forEach((button) => {
        button.addEventListener("click", async () => {
            try {
                if (tokenStore.accessToken) {
                    await requestJson("/api/users/logout", {
                        method: "POST",
                        auth: true
                    });
                }
            } catch (error) {
                // The client session should be cleared even if the server token is already invalid.
            } finally {
                tokenStore.clear();
                syncAuthHeader();
                window.location.href = "/posts";
            }
        });
    });
}

function bindPostForm() {
    const form = document.querySelector("[data-post-form]");

    if (!form) {
        return;
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const message = form.querySelector("[data-form-message]");
        const formData = new FormData(form);
        const payload = {
            title: formData.get("title")?.toString().trim(),
            content: formData.get("content")?.toString().trim()
        };

        if (!payload.title || !payload.content) {
            setMessage(message, "제목과 내용을 모두 입력해주세요.", true);
            return;
        }

        if (!tokenStore.accessToken) {
            setMessage(message, "글 작성은 로그인이 필요합니다.", true);
            return;
        }

        try {
            const response = await requestJson("/api/posts", {
                method: "POST",
                auth: true,
                body: JSON.stringify(payload)
            });

            setMessage(message, "포스트가 등록되었습니다.", false);
            window.setTimeout(() => {
                window.location.href = `/posts/${response.data.id}`;
            }, 500);
        } catch (error) {
            setMessage(message, error.message, true);
        }
    });
}

function bindComments() {
    const layout = document.querySelector("[data-post-id]");
    const form = document.querySelector("[data-comment-form]");
    const list = document.querySelector("[data-comment-list]");

    if (!layout || !form || !list) {
        return;
    }

    const postId = layout.dataset.postId;
    loadComments(postId, list);

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        const message = form.querySelector("[data-form-message]");
        const content = new FormData(form).get("content")?.toString().trim();

        if (!content) {
            setMessage(message, "댓글 내용을 입력해주세요.", true);
            return;
        }

        if (!tokenStore.accessToken) {
            setMessage(message, "댓글 작성은 로그인이 필요합니다.", true);
            return;
        }

        try {
            await requestJson(`/api/posts/${postId}/comments`, {
                method: "POST",
                auth: true,
                body: JSON.stringify({content, parentId: null})
            });
            form.reset();
            setMessage(message, "댓글이 등록되었습니다.", false);
            await loadComments(postId, list);
        } catch (error) {
            setMessage(message, error.message, true);
        }
    });
}

async function loadComments(postId, list) {
    try {
        const response = await requestJson(`/api/posts/${postId}/comments?page=0&size=20`);
        const comments = response.data?.comments || [];
        updateCommentCount(response.data?.totalCount ?? comments.length);
        renderComments(comments, list);
    } catch (error) {
        updateCommentCount(0);
        renderComments([], list);
    }
}

function updateCommentCount(count) {
    document.querySelectorAll("[data-comment-count]").forEach((element) => {
        element.textContent = `댓글 ${count}개`;
    });
}

function renderComments(comments, list) {
    list.innerHTML = "";

    if (comments.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty-state";
        empty.textContent = "아직 표시할 댓글이 없습니다.";
        list.append(empty);
        return;
    }

    comments.forEach((comment) => {
        const item = document.createElement("article");
        item.className = "comment-item";

        const author = document.createElement("p");
        author.className = "comment-author";
        author.textContent = comment.authorNickname || "익명";

        const content = document.createElement("p");
        content.textContent = comment.content;

        item.append(author, content);
        list.append(item);
    });
}

async function requestJson(url, options = {}) {
    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {})
    };

    if (options.auth && tokenStore.accessToken) {
        headers.Authorization = `Bearer ${tokenStore.accessToken}`;
    }

    const response = await fetch(url, {
        ...options,
        headers
    });

    const body = await response.json().catch(() => null);

    if (!response.ok || body?.success === false) {
        throw new Error(body?.message || "요청을 처리하지 못했습니다.");
    }

    return body;
}

function setMessage(element, text, isError) {
    if (!element) {
        return;
    }

    element.textContent = text;
    element.classList.toggle("is-error", isError);
    element.classList.toggle("is-success", !isError && Boolean(text));
}
