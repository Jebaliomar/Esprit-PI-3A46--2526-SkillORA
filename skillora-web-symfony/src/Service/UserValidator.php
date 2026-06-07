<?php

namespace App\Service;

use App\Entity\User;

/**
 * UserValidator Service
 * 
 * This service validates business rules for User entity.
 * Created for PIDEV Sprint Testing - Unit Tests Workshop
 * 
 * Business Rules:
 * 1. Email must be valid format
 * 2. Password must be at least 8 characters
 * 3. First name and last name cannot be empty
 * 4. Names must be at least 2 characters
 */
class UserValidator
{
    /**
     * Validate email format
     * 
     * @param string $email
     * @return bool
     * @throws \InvalidArgumentException
     */
    public function validateEmail(string $email): bool
    {
        if (empty($email)) {
            throw new \InvalidArgumentException('Email is required');
        }
        
        if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
            throw new \InvalidArgumentException('Invalid email format');
        }
        
        return true;
    }
    
    /**
     * Validate password strength
     * 
     * @param string $password
     * @return bool
     * @throws \InvalidArgumentException
     */
    public function validatePassword(string $password): bool
    {
        if (empty($password)) {
            throw new \InvalidArgumentException('Password is required');
        }
        
        if (strlen($password) < 8) {
            throw new \InvalidArgumentException('Password must be at least 8 characters');
        }
        
        return true;
    }
    
    /**
     * Validate name (first name or last name)
     * 
     * @param string $name
     * @param string $fieldName (e.g., "First name", "Last name")
     * @return bool
     * @throws \InvalidArgumentException
     */
    public function validateName(string $name, string $fieldName): bool
    {
        if (empty(trim($name))) {
            throw new \InvalidArgumentException($fieldName . ' is required');
        }
        
        if (strlen($name) < 2) {
            throw new \InvalidArgumentException($fieldName . ' must be at least 2 characters');
        }
        
        return true;
    }
    
    /**
     * Validate complete User entity
     * 
     * @param User $user
     * @return bool
     * @throws \InvalidArgumentException
     */
    public function validateUser(User $user): bool
    {
        $this->validateEmail($user->getEmail());
        
        if ($user->getFirstName()) {
            $this->validateName($user->getFirstName(), 'First name');
        }
        
        if ($user->getLastName()) {
            $this->validateName($user->getLastName(), 'Last name');
        }
        
        return true;
    }
}
