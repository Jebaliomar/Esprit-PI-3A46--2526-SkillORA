<?php

namespace App\Service;

use App\Entity\Answer;
use Doctrine\ORM\EntityManagerInterface;

class AnswerPlagiarismOrchestrator
{
    public function __construct(
        private EntityManagerInterface $em,
        private AiSuspicionScorer $aiScorer,
        private PlagiarismSearchClient $plagiarismSearchClient, // ✅ AJOUT
    ) {}

    public function analyzeAndSave(Answer $answer): Answer
    {
        $text = trim((string) $answer->getContent());

        // ✅ IA suspicion (local algorithm - should always work)
        try {
            $ai = $this->aiScorer->score($text);
            $answer->setAiSuspicionPercent((int) ($ai['percent'] ?? 0));
        } catch (\Throwable $e) {
            // Fallback to 0 if AI scoring fails
            $answer->setAiSuspicionPercent(0);
        }

        // ✅ Web plagiarism (PLAGIARISMSEARCH - external API may fail)
        try {
            $web = $this->plagiarismSearchClient->check($text);
            $answer->setWebPlagiarismPercent((int) ($web['percent'] ?? 0));
            $answer->setWebSources($web['sources'] ?? []);
        } catch (\Throwable $e) {
            // Fallback to 0 if web check fails (API error, invalid key, etc.)
            $answer->setWebPlagiarismPercent(0);
            $answer->setWebSources([]);
        }

        $answer->setLastPlagiarismCheckAt(new \DateTimeImmutable());

        $this->em->persist($answer);
        $this->em->flush();

        return $answer;
    }
}