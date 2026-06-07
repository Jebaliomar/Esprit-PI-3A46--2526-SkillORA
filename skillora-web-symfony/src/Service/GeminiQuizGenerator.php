<?php

namespace App\Service;

use App\Entity\Answer;
use App\Entity\Evaluation;
use App\Entity\Question;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Contracts\HttpClient\HttpClientInterface;

class GeminiQuizGenerator
{
    public function __construct(
        private EntityManagerInterface $em,
        private HttpClientInterface $httpClient,
        private string $geminiApiKey,
    ) {}

    public function generateMcq(Evaluation $evaluation, string $topic, int $count = 5): array
    {
        if (strtoupper((string) $evaluation->getType()) !== 'QUIZ') {
            throw new \RuntimeException('AI generation only works for QUIZ type.');
        }

        $existing = $this->em->getRepository(Question::class)->count(['evaluation' => $evaluation]);
        if ($existing > 0) {
            throw new \RuntimeException('Questions already exist for this quiz.');
        }
        
        // Validate API key
        if (empty($this->geminiApiKey) || $this->geminiApiKey === 'your_gemini_api_key_here') {
            throw new \RuntimeException('Gemini API key is not configured. Please set GEMINI_API_KEY in .env file.');
        }

        $count = max(1, min(10, $count));
        $topic = trim($topic) ?: 'General knowledge';

        $prompt = "Generate {$count} multiple choice questions about: {$topic}\n\n";
        $prompt .= "Return ONLY valid JSON in this exact format:\n";
        $prompt .= "{\n";
        $prompt .= '  "questions": [' . "\n";
        $prompt .= "    {\n";
        $prompt .= '      "question": "question text",' . "\n";
        $prompt .= '      "options": ["option A", "option B", "option C", "option D"],' . "\n";
        $prompt .= '      "correct_index": 0,' . "\n";
        $prompt .= '      "explanation": "short explanation"' . "\n";
        $prompt .= "    }\n";
        $prompt .= "  ]\n";
        $prompt .= "}\n\n";
        $prompt .= "Rules:\n";
        $prompt .= "- Exactly 4 options\n";
        $prompt .= "- correct_index must be 0, 1, 2, or 3\n";
        $prompt .= "- Explanation should be one short sentence\n";
        $prompt .= "- Return ONLY the JSON, no other text";

        try {
            $response = $this->httpClient->request('POST', 
                'https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash-lite:generateContent?key=' . $this->geminiApiKey,
                [
                    'json' => [
                        'contents' => [
                            [
                                'parts' => [
                                    ['text' => $prompt]
                                ]
                            ]
                        ],
                        'generationConfig' => [
                            'temperature' => 0.3,
                            'maxOutputTokens' => 2048,
                        ]
                    ],
                    'timeout' => 60,
                ]
            );

            $data = $response->toArray();
            
            if (!isset($data['candidates'][0]['content']['parts'][0]['text'])) {
                throw new \RuntimeException('Invalid Gemini API response');
            }

            $text = $data['candidates'][0]['content']['parts'][0]['text'];
            
            // Extract JSON from response (remove markdown code blocks if present)
            $text = preg_replace('/```json\s*/', '', $text);
            $text = preg_replace('/```\s*$/', '', $text);
            $text = trim($text);

            $jsonData = json_decode($text, true, 512, JSON_THROW_ON_ERROR);

            if (!isset($jsonData['questions']) || !is_array($jsonData['questions'])) {
                throw new \RuntimeException('Invalid JSON format from Gemini');
            }

            $created = [];

            foreach ($jsonData['questions'] as $q) {
                if (
                    !isset($q['question'], $q['options'], $q['correct_index']) ||
                    !is_array($q['options']) ||
                    count($q['options']) !== 4
                ) {
                    continue;
                }

                $correct = (int) $q['correct_index'];
                if ($correct < 0 || $correct > 3) {
                    continue;
                }

                $question = (new Question())
                    ->setEvaluation($evaluation)
                    ->setType('MCQ')
                    ->setScore(1)
                    ->setContent(trim((string) $q['question']))
                    ->setExplanation(trim((string) ($q['explanation'] ?? 'No explanation provided')));

                foreach ($q['options'] as $i => $opt) {
                    $answer = (new Answer())
                        ->setRole('CHOICE')
                        ->setContent(trim((string) $opt))
                        ->setIsCorrect($i === $correct);

                    $question->addAnswer($answer);
                }

                $this->em->persist($question);
                $created[] = $question;
            }

            if (empty($created)) {
                throw new \RuntimeException('No valid questions were generated');
            }

            $evaluation->calculateTotalScore();
            $this->em->flush();

            return $created;

        } catch (\Symfony\Contracts\HttpClient\Exception\ClientExceptionInterface $e) {
            $response = $e->getResponse();
            $statusCode = $response->getStatusCode();
            $content = $response->getContent(false);
            
            throw new \RuntimeException(
                "Gemini API Error (HTTP {$statusCode}): " . substr($content, 0, 200),
                0,
                $e
            );
        } catch (\JsonException $e) {
            throw new \RuntimeException('Failed to parse JSON response from Gemini: ' . $e->getMessage(), 0, $e);
        } catch (\Throwable $e) {
            throw new \RuntimeException('Gemini AI Error: ' . $e->getMessage(), 0, $e);
        }
    }
}
