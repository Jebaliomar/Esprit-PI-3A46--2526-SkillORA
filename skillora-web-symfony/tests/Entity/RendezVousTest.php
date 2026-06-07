<?php

namespace App\Tests\Entity;

use App\Entity\AvailabilitySlot;
use App\Entity\Course;
use App\Entity\RendezVous;
use App\Entity\User;
use PHPUnit\Framework\TestCase;

class RendezVousTest extends TestCase
{
    public function testDefaultValues(): void
    {
        $rendezVous = new RendezVous();

        $this->assertSame(RendezVous::STATUS_EN_ATTENTE, $rendezVous->getStatut());
        $this->assertSame(RendezVous::TYPE_ONLINE, $rendezVous->getMeetingType());
        $this->assertInstanceOf(\DateTimeInterface::class, $rendezVous->getCreatedAt());
    }

    public function testSettersAndGetters(): void
    {
        $rendezVous = new RendezVous();
        $student = new User();
        $professor = new User();
        $course = new Course();
        $slot = new AvailabilitySlot();

        $rendezVous
            ->setStudent($student)
            ->setProfessor($professor)
            ->setCourse($course)
            ->setSlot($slot)
            ->setStatut(RendezVous::STATUS_CONFIRME)
            ->setMeetingType(RendezVous::TYPE_IN_PERSON)
            ->setMeetingLink('https://meet.example.com/123')
            ->setLocation('A101')
            ->setLocationLabel('Campus A')
            ->setLocationLat(36.8065)
            ->setLocationLng(10.1815)
            ->setMessage('Need help with exam prep')
            ->setRefusalReason('N/A')
            ->setCoursePdfName('course.pdf');

        $this->assertSame($student, $rendezVous->getStudent());
        $this->assertSame($professor, $rendezVous->getProfessor());
        $this->assertSame($course, $rendezVous->getCourse());
        $this->assertSame($slot, $rendezVous->getSlot());
        $this->assertSame(RendezVous::STATUS_CONFIRME, $rendezVous->getStatut());
        $this->assertSame(RendezVous::TYPE_IN_PERSON, $rendezVous->getMeetingType());
        $this->assertSame('https://meet.example.com/123', $rendezVous->getMeetingLink());
        $this->assertSame('A101', $rendezVous->getLocation());
        $this->assertSame('Campus A', $rendezVous->getLocationLabel());
        $this->assertSame(36.8065, $rendezVous->getLocationLat());
        $this->assertSame(10.1815, $rendezVous->getLocationLng());
        $this->assertSame('Need help with exam prep', $rendezVous->getMessage());
        $this->assertSame('N/A', $rendezVous->getRefusalReason());
        $this->assertSame('course.pdf', $rendezVous->getCoursePdfName());
    }
}
