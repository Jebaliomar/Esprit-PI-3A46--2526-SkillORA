<?php

namespace App\Controller;

use App\Entity\User;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\JsonResponse;
use Symfony\Component\Routing\Annotation\Route;
use Symfony\Component\Security\Http\Attribute\IsGranted;

#[Route('/galaxy')]
class GalaxyController extends AbstractController
{
    public function __construct(
        private EntityManagerInterface $em,
    ) {}

    /**
     * AI Star Name Generation
     * Generates a unique cosmic name for the user's star
     * Cached to avoid regeneration
     */
    #[Route('/star-name', name: 'galaxy_star_name', methods: ['GET'])]
    #[IsGranted('ROLE_USER')]
    public function starName(): JsonResponse
    {
        /** @var User $user */
        $user = $this->getUser();

        // For now, generate a simple star name based on username
        // You can implement AI generation later with OpenRouter
        $username = $user->getUsername() ?? $user->getFirstName();
        $memberDays = $user->getCreatedAt()
            ? (new \DateTimeImmutable())->diff($user->getCreatedAt())->days
            : 0;

        // Simple classification based on account age
        $starType = match(true) {
            $memberDays < 7 => 'blue_dwarf',
            $memberDays < 30 => 'yellow_giant',
            $memberDays < 90 => 'red_supergiant',
            default => 'white_nova'
        };

        $starName = $username . ', The Rising Star';
        $tagline = 'A steady light burning bright in the cosmos.';

        return $this->json([
            'starName' => $starName,
            'starType' => $starType,
            'tagline'  => $tagline,
            'cached'   => false,
        ]);
    }

    /**
     * Star Evolution Forecast
     * Predicts user's star evolution based on activity
     */
    #[Route('/star-forecast', name: 'galaxy_star_forecast', methods: ['GET'])]
    #[IsGranted('ROLE_USER')]
    public function starForecast(): JsonResponse
    {
        /** @var User $user */
        $user = $this->getUser();
        
        $memberDays = $user->getCreatedAt()
            ? (new \DateTimeImmutable())->diff($user->getCreatedAt())->days
            : 0;

        $starType = match(true) {
            $memberDays < 7 => 'blue_dwarf',
            $memberDays < 30 => 'yellow_giant',
            $memberDays < 90 => 'red_supergiant',
            default => 'white_nova'
        };

        return $this->json([
            'currentType'  => $starType,
            'currentName'  => ($user->getUsername() ?? $user->getFirstName()) . ', The Rising Star',
            'forecast'     => 'Your star burns with quiet determination.',
            'futureType'   => 'red_supergiant',
            'daysToEvolve' => 14,
            'momentum'     => 'rising',
            'stats'        => [
                'streak'  => $memberDays,
                'points'  => $memberDays * 10,
                'decks'   => 0,
                'correct' => 0,
            ],
        ]);
    }

    /**
     * Users Data for Admin Galaxy
     * Returns all users as stars for 3D visualization
     */
    #[Route('/users-data', name: 'galaxy_users_data', methods: ['GET'])]
    #[IsGranted('ROLE_ADMIN')]
    public function usersData(): JsonResponse
    {
        $users = $this->em->getRepository(User::class)->findAll();
        $now   = new \DateTimeImmutable();

        $data = array_map(function (User $u) use ($now): array {
            $daysOld = $u->getCreatedAt()
                ? $now->diff($u->getCreatedAt())->days
                : 0;

            $role = $u->isAdmin() ? 'admin' : 'user';

            return [
                'id'      => $u->getId(),
                'name'    => $u->getFirstName() . ' ' . $u->getLastName(),
                'role'    => $role,
                'banned'  => $u->isBanned(),
                'daysOld' => $daysOld,
            ];
        }, $users);

        return $this->json($data);
    }

}
