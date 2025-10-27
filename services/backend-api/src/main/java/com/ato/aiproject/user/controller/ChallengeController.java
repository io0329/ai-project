package com.ato.aiproject.user.controller;

import com.ato.aiproject.user.dto.ChallengesResponseDto;
import com.ato.aiproject.user.service.ChallengeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class ChallengeController {

    private final ChallengeService challengeService;

    /**
     * GET /api/users/me/challenges
     * 오늘의 챌린지 목록 조회
     */
    @GetMapping("/challenges")
    public ResponseEntity<ChallengesResponseDto> getChallenges(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");

            ChallengesResponseDto response = challengeService.getChallenges(token);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ChallengesResponseDto errorResponse = ChallengesResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .challenges(null)
                    .build();

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
