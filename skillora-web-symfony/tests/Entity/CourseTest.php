<?php

namespace App\Tests\Entity;

use App\Entity\Course;
use App\Entity\CourseSection;
use PHPUnit\Framework\TestCase;

class CourseTest extends TestCase
{
    public function testSettersAndGetters(): void
    {
        $course = new Course();
        $created = new \DateTimeImmutable('2026-03-01 10:00:00');
        $updated = new \DateTimeImmutable('2026-03-01 11:00:00');

        $course
            ->setTitle('Symfony Basics')
            ->setCategory('Development')
            ->setDescription('Course description')
            ->setThumbnail('/uploads/course.jpg')
            ->setStatus('draft')
            ->setCreatedAt($created)
            ->setUpdatedAt($updated);

        $this->assertSame('Symfony Basics', $course->getTitle());
        $this->assertSame('Development', $course->getCategory());
        $this->assertSame('Course description', $course->getDescription());
        $this->assertSame('/uploads/course.jpg', $course->getThumbnail());
        $this->assertSame('draft', $course->getStatus());
        $this->assertSame($created, $course->getCreatedAt());
        $this->assertSame($updated, $course->getUpdatedAt());
    }

    public function testSectionAssociation(): void
    {
        $course = new Course();
        $section = (new CourseSection())->setTitle('Intro')->setPosition(1);

        $course->addSection($section);

        $this->assertCount(1, $course->getSections());
        $this->assertSame($course, $section->getCourse());

        $course->removeSection($section);

        $this->assertCount(0, $course->getSections());
        $this->assertNull($section->getCourse());
    }

    public function testLifecycleCallbacks(): void
    {
        $course = new Course();

        $course->onPrePersist();
        $this->assertInstanceOf(\DateTimeImmutable::class, $course->getCreatedAt());
        $this->assertInstanceOf(\DateTimeImmutable::class, $course->getUpdatedAt());

        $beforeUpdate = $course->getUpdatedAt();
        $course->onPreUpdate();

        $this->assertInstanceOf(\DateTimeImmutable::class, $course->getUpdatedAt());
        $this->assertGreaterThanOrEqual($beforeUpdate, $course->getUpdatedAt());
    }
}
