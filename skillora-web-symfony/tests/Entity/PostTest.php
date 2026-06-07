<?php

namespace App\Tests\Entity;

use App\Entity\Post;
use App\Entity\Reply;
use App\Entity\Tag;
use App\Entity\User;
use PHPUnit\Framework\TestCase;

class PostTest extends TestCase
{
    public function testSettersAndGetters(): void
    {
        $post = new Post();
        $author = new User();

        $post
            ->setType('discussion')
            ->setTitle('Testing in Symfony')
            ->setTopic('phpunit')
            ->setContent('Content body')
            ->setAuthor($author);

        $this->assertSame('discussion', $post->getType());
        $this->assertSame('Testing in Symfony', $post->getTitle());
        $this->assertSame('phpunit', $post->getTopic());
        $this->assertSame('Content body', $post->getContent());
        $this->assertSame($author, $post->getAuthor());
    }

    public function testLifecycleCallbacksSetDates(): void
    {
        $post = new Post();
        $post->onPrePersist();
        $this->assertInstanceOf(\DateTimeInterface::class, $post->getCreatedAt());

        $post->onPreUpdate();
        $this->assertInstanceOf(\DateTimeInterface::class, $post->getUpdatedAt());
    }

    public function testTagCollectionBehavior(): void
    {
        $post = new Post();
        $tag = (new Tag())->setName('php')->setSlug('php');

        $post->addTag($tag)->addTag($tag);
        $this->assertCount(1, $post->getTags());

        $post->removeTag($tag);
        $this->assertCount(0, $post->getTags());
    }

    public function testReplyCollectionBehavior(): void
    {
        $post = new Post();
        $reply = new Reply();

        $post->addReply($reply);
        $this->assertCount(1, $post->getReplies());
        $this->assertSame($post, $reply->getPost());
        $this->assertSame(1, $post->getReplyCount());

        $post->removeReply($reply);
        $this->assertCount(0, $post->getReplies());
        $this->assertSame(0, $post->getReplyCount());
    }
}
