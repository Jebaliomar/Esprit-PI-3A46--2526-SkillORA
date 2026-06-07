<?php

namespace App\Service;

class OllamaHangmanGenerator
{
    // Removed OllamaClient dependency - using word bank instead
    private array $wordBank = [
        'symfony' => [
            ['title' => 'Symfony Hangman', 'hint' => 'A PHP framework for web applications', 'answer' => 'SYMFONY'],
            ['title' => 'Controller', 'hint' => 'Handles HTTP requests in MVC pattern', 'answer' => 'CONTROLLER'],
            ['title' => 'Router', 'hint' => 'Maps URLs to controllers', 'answer' => 'ROUTER'],
            ['title' => 'Entity', 'hint' => 'Represents a database table in Doctrine', 'answer' => 'ENTITY'],
            ['title' => 'Service', 'hint' => 'Reusable business logic component', 'answer' => 'SERVICE'],
            ['title' => 'Bundle', 'hint' => 'A plugin or package in Symfony', 'answer' => 'BUNDLE'],
            ['title' => 'Doctrine', 'hint' => 'ORM used by Symfony for database', 'answer' => 'DOCTRINE'],
            ['title' => 'Template', 'hint' => 'File that defines HTML structure', 'answer' => 'TEMPLATE'],
            ['title' => 'Repository', 'hint' => 'Class that queries database entities', 'answer' => 'REPOSITORY'],
        ],
        'python' => [
            ['title' => 'Python', 'hint' => 'Popular high-level programming language', 'answer' => 'PYTHON'],
            ['title' => 'Function', 'hint' => 'Reusable block of code', 'answer' => 'FUNCTION'],
            ['title' => 'Variable', 'hint' => 'Stores data in memory', 'answer' => 'VARIABLE'],
            ['title' => 'Django', 'hint' => 'Web framework for Python', 'answer' => 'DJANGO'],
            ['title' => 'Module', 'hint' => 'File containing Python code', 'answer' => 'MODULE'],
            ['title' => 'Class', 'hint' => 'Blueprint for creating objects', 'answer' => 'CLASS'],
            ['title' => 'Iterator', 'hint' => 'Object that can be looped over', 'answer' => 'ITERATOR'],
        ],
        'database' => [
            ['title' => 'Database', 'hint' => 'Structured collection of data', 'answer' => 'DATABASE'],
            ['title' => 'Query', 'hint' => 'Request for data from database', 'answer' => 'QUERY'],
            ['title' => 'Table', 'hint' => 'Organizes data in rows and columns', 'answer' => 'TABLE'],
            ['title' => 'Index', 'hint' => 'Improves database search speed', 'answer' => 'INDEX'],
            ['title' => 'Schema', 'hint' => 'Structure of database tables', 'answer' => 'SCHEMA'],
            ['title' => 'Migration', 'hint' => 'Changes database structure over time', 'answer' => 'MIGRATION'],
        ],
        'programming' => [
            ['title' => 'Algorithm', 'hint' => 'Step-by-step problem solving method', 'answer' => 'ALGORITHM'],
            ['title' => 'Function', 'hint' => 'Reusable block of code', 'answer' => 'FUNCTION'],
            ['title' => 'Variable', 'hint' => 'Stores data in memory', 'answer' => 'VARIABLE'],
            ['title' => 'Loop', 'hint' => 'Repeats code multiple times', 'answer' => 'LOOP'],
            ['title' => 'Array', 'hint' => 'Collection of elements', 'answer' => 'ARRAY'],
            ['title' => 'String', 'hint' => 'Sequence of characters', 'answer' => 'STRING'],
            ['title' => 'Boolean', 'hint' => 'True or false value', 'answer' => 'BOOLEAN'],
            ['title' => 'Integer', 'hint' => 'Whole number', 'answer' => 'INTEGER'],
            ['title' => 'Object', 'hint' => 'Instance of a class', 'answer' => 'OBJECT'],
            ['title' => 'Method', 'hint' => 'Function inside a class', 'answer' => 'METHOD'],
        ],
    ];

    public function generate(string $topic = 'symfony', string $level = 'easy'): array
    {
        $topic = trim(strtolower($topic)) ?: 'programming';
        
        // Try to find matching topic in word bank
        $words = null;
        foreach ($this->wordBank as $key => $wordList) {
            if (str_contains($topic, $key) || str_contains($key, $topic)) {
                $words = $wordList;
                break;
            }
        }
        
        // Default to programming words if no match
        if (!$words) {
            $words = $this->wordBank['programming'];
        }
        
        // Pick a random word from the list
        $randomWord = $words[array_rand($words)];
        
        return [
            'title' => $randomWord['title'],
            'hint' => $randomWord['hint'],
            'answer' => $randomWord['answer'],
        ];
    }

}