<?php

namespace App\Repository;

use App\Entity\SkilloraKbArticle;
use Doctrine\Bundle\DoctrineBundle\Repository\ServiceEntityRepository;
use Doctrine\Persistence\ManagerRegistry;

/**
 * @extends ServiceEntityRepository<SkilloraKbArticle>
 */
class SkilloraKbArticleRepository extends ServiceEntityRepository
{
    public function __construct(ManagerRegistry $registry)
    {
        parent::__construct($registry, SkilloraKbArticle::class);
    }
}
