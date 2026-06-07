<?php

namespace App\Tests\Entity;

use App\Entity\Evaluation;
use App\Entity\Question;
use Doctrine\Common\Collections\ArrayCollection;
use PHPUnit\Framework\TestCase;

class EvaluationTest extends TestCase
{
    public function testDefaultState(): void
    {
        $evaluation = new Evaluation();

        $this->assertNull($evaluation->getTitle());
        $this->assertNull($evaluation->getDescription());
        $this->assertNull($evaluation->getType());
        $this->assertNull($evaluation->getDuration());
        $this->assertSame(0, $evaluation->getTotalScore());
        $this->assertInstanceOf(\DateTimeImmutable::class, $evaluation->getCreatedAt());
        $this->assertCount(0, $evaluation->getQuestions());
        $this->assertCount(0, $evaluation->getUserEvaluations());
    }

    public function testSettersAndGetters(): void
    {
        $evaluation = new Evaluation();

        $evaluation
            ->setTitle('Midterm')
            ->setDescription('Chapter 1-5')
            ->setType('EXAM')
            ->setDuration(90)
            ->setTotalScore(20)
            ->setDocxPath('/docs/midterm.docx')
            ->setPdfPath('/docs/midterm.pdf');

        $this->assertSame('Midterm', $evaluation->getTitle());
        $this->assertSame('Chapter 1-5', $evaluation->getDescription());
        $this->assertSame('EXAM', $evaluation->getType());
        $this->assertSame(90, $evaluation->getDuration());
        $this->assertSame(20, $evaluation->getTotalScore());
        $this->assertSame('/docs/midterm.docx', $evaluation->getDocxPath());
        $this->assertSame('/docs/midterm.pdf', $evaluation->getPdfPath());
    }

    public function testCalculateTotalScoreFromQuestions(): void
    {
        $evaluation = new Evaluation();
        $q1 = (new Question())->setScore(7);
        $q2 = (new Question())->setScore(13);

        $reflection = new \ReflectionProperty(Evaluation::class, 'questions');
        $reflection->setValue($evaluation, new ArrayCollection([$q1, $q2]));

        $evaluation->calculateTotalScore();

        $this->assertSame(20, $evaluation->getTotalScore());
    }
}
