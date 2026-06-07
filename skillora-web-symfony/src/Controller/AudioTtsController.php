<?php

namespace App\Controller;

use App\Entity\Evaluation;
use App\Entity\EvaluationAudioAttempt;
use App\Entity\Question;
use App\Entity\QuestionAudioAttempt;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\JsonResponse;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\Routing\Annotation\Route;
use Symfony\Component\Security\Http\Attribute\IsGranted;

#[Route('/tts')]
#[IsGranted('ROLE_USER')]
class AudioTtsController extends AbstractController
{
    // QUIZ: Get remaining attempts for a question
    #[Route('/question/{id}/status', name: 'tts_question_status', methods: ['GET'])]
    public function questionStatus(
        Question $question,
        EntityManagerInterface $em
    ): JsonResponse {
        $user = $this->getUser();
        if (!$user) return $this->json(['ok' => false], 401);

        $max = 2;

        $attempt = $em->getRepository(QuestionAudioAttempt::class)->findOneBy([
            'user' => $user,
            'question' => $question,
        ]);

        $playCount = $attempt ? $attempt->getPlayCount() : 0;

        return $this->json([
            'ok' => true,
            'remaining' => max(0, $max - $playCount),
            'max' => $max,
        ]);
    }

    // QUIZ: 2 plays per question
    #[Route('/question/{id}/play', name: 'tts_question_play', methods: ['POST'])]
    public function playQuestion(
        Question $question,
        Request $request,
        EntityManagerInterface $em
    ): JsonResponse {
        $user = $this->getUser();
        if (!$user) return $this->json(['ok' => false], 401);

        $max = 2;

        $attempt = $em->getRepository(QuestionAudioAttempt::class)->findOneBy([
            'user' => $user,
            'question' => $question,
        ]);

        if (!$attempt) {
            $attempt = new QuestionAudioAttempt();
            if ($user instanceof \App\Entity\User) {
                $attempt->setUser($user);
            }
            $attempt->setQuestion($question);
            $em->persist($attempt);
        }

        if ($attempt->getPlayCount() >= $max) {
            return $this->json([
                'ok' => false,
                'reason' => 'limit',
                'remaining' => 0,
                'max' => $max,
            ], 429);
        }

        $attempt->inc();
        $em->flush();

        return $this->json([
            'ok' => true,
            'remaining' => $max - $attempt->getPlayCount(),
            'max' => $max,
        ]);
    }

    // EXAM: Get remaining attempts for an evaluation
    #[Route('/evaluation/{id}/status', name: 'tts_evaluation_status', methods: ['GET'])]
    public function evaluationStatus(
        Evaluation $evaluation,
        EntityManagerInterface $em
    ): JsonResponse {
        $user = $this->getUser();
        if (!$user) return $this->json(['ok' => false], 401);

        $max = 4;

        $attempt = $em->getRepository(EvaluationAudioAttempt::class)->findOneBy([
            'user' => $user,
            'evaluation' => $evaluation,
        ]);

        $playCount = $attempt ? $attempt->getPlayCount() : 0;

        return $this->json([
            'ok' => true,
            'remaining' => max(0, $max - $playCount),
            'max' => $max,
        ]);
    }

    // EXAM: 4 plays per whole evaluation
    #[Route('/evaluation/{id}/play', name: 'tts_evaluation_play', methods: ['POST'])]
    public function playEvaluation(
        Evaluation $evaluation,
        EntityManagerInterface $em
    ): JsonResponse {
        $user = $this->getUser();
        if (!$user instanceof \App\Entity\User) {
            return $this->json(['ok' => false], 401);
        }

        // Only allow for EXAM (optional safety)
        if (strtoupper((string)$evaluation->getType()) !== 'EXAM') {
            return $this->json(['ok' => false, 'reason' => 'not_exam'], 400);
        }

        $max = 4;

        $attempt = $em->getRepository(EvaluationAudioAttempt::class)->findOneBy([
            'user' => $user,
            'evaluation' => $evaluation,
        ]);

        if (!$attempt) {
            $attempt = new EvaluationAudioAttempt();
            $attempt->setUser($user);
            $attempt->setEvaluation($evaluation);
            $em->persist($attempt);
        }

        if ($attempt->getPlayCount() >= $max) {
            return $this->json([
                'ok' => false,
                'reason' => 'limit',
                'remaining' => 0,
                'max' => $max,
            ], 429);
        }

        $attempt->inc();
        $em->flush();

        return $this->json([
            'ok' => true,
            'remaining' => $max - $attempt->getPlayCount(),
            'max' => $max,
        ]);
    }
}