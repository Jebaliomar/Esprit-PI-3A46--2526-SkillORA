<?php

namespace App\Service;

class OllamaWordGameGenerator
{
    // Removed OllamaClient dependency - using predefined games
    private array $gameBank = [
        'symfony' => [
            'title' => 'Symfony Framework',
            'theme' => 'symfony',
            'letters' => 'SYMFONY',
            'words' => ['SYMFONY', 'ROUTE', 'FORM', 'VIEW', 'CACHE', 'EVENT', 'DEBUG', 'TOKEN', 'ENTITY', 'SERVICE'],
        ],
        'python' => [
            'title' => 'Python Programming',
            'theme' => 'python',
            'letters' => 'PYTHON',
            'words' => ['PYTHON', 'FUNCTION', 'CLASS', 'MODULE', 'IMPORT', 'LOOP', 'LIST', 'DICT', 'STRING', 'INTEGER'],
        ],
        'database' => [
            'title' => 'Database Concepts',
            'theme' => 'database',
            'letters' => 'DATABASE',
            'words' => ['DATABASE', 'TABLE', 'QUERY', 'INDEX', 'SCHEMA', 'MIGRATION', 'RELATION', 'FIELD'],
        ],
        'programming' => [
            'title' => 'Programming Basics',
            'theme' => 'programming',
            'letters' => 'PROGRAM',
            'words' => ['PROGRAM', 'CODE', 'VARIABLE', 'FUNCTION', 'CLASS', 'OBJECT', 'ARRAY', 'LOOP', 'METHOD', 'STRING'],
        ],
    ];

    public function generate(string $theme = 'symfony', string $level = 'easy'): array
    {
        $theme = trim(strtolower($theme)) ?: 'programming';
        
        // Find matching game in bank
        $game = null;
        foreach ($this->gameBank as $key => $gameData) {
            if (str_contains($theme, $key) || str_contains($key, $theme)) {
                $game = $gameData;
                break;
            }
        }
        
        // Default to programming if no match
        if (!$game) {
            $game = $this->gameBank['programming'];
        }
        
        return $game;
    }
}