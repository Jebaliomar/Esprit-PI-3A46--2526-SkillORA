<?php

namespace App\Tests\Entity;

use App\Entity\Event;
use PHPUnit\Framework\TestCase;

class EventTest extends TestCase
{
    public function testSettersAndGetters(): void
    {
        $event = new Event();
        $start = new \DateTimeImmutable('2026-03-10 10:00:00');
        $end = new \DateTimeImmutable('2026-03-10 12:00:00');

        $event
            ->setTitle('Workshop')
            ->setDescription('Unit testing workshop')
            ->setStartDate($start)
            ->setEndDate($end)
            ->setEventType('formation')
            ->setPriceType('gratuit')
            ->setImage('/uploads/event.jpg')
            ->setSalleId(7);

        $this->assertSame('Workshop', $event->getTitle());
        $this->assertSame('Unit testing workshop', $event->getDescription());
        $this->assertSame($start, $event->getStartDate());
        $this->assertSame($end, $event->getEndDate());
        $this->assertSame('formation', $event->getEventType());
        $this->assertSame('gratuit', $event->getPriceType());
        $this->assertSame('/uploads/event.jpg', $event->getImage());
        $this->assertSame(7, $event->getSalleId());
    }

    public function testNullableFieldsCanBeCleared(): void
    {
        $event = new Event();
        $event->setDescription(null)->setImage(null)->setSalleId(null);

        $this->assertNull($event->getDescription());
        $this->assertNull($event->getImage());
        $this->assertNull($event->getSalleId());
    }
}
