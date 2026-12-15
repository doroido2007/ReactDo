package com.example.todo.config;

import java.io.IOException;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * このPCで開いたこの画面からの操作だけを受け付ける。
 * ほかのWebサイトが、裏でタスクを追加・削除するのを防ぐ。
 */
@Component
public class LocalOnlyFilter extends OncePerRequestFilter {

	private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1");

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		if (!LOCAL_HOSTS.contains(request.getServerName())) {
			response.sendError(HttpStatus.FORBIDDEN.value());
			return;
		}
		// 送信（POST）は、ブラウザが付ける送信元（Origin）がこの画面と同じときだけ受け付ける
		String origin = request.getHeader("Origin");
		int port = request.getServerPort();
		String self = request.getScheme() + "://" + request.getServerName() + (port == 80 ? "" : ":" + port);
		if (request.getMethod().equals("POST") && origin != null && !origin.equals(self)) {
			response.sendError(HttpStatus.FORBIDDEN.value());
			return;
		}
		chain.doFilter(request, response);
	}
}
