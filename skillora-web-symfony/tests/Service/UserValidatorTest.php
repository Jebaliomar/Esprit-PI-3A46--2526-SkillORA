<?php

namespace App\Tests\Service;

use App\Entity\User;
use App\Service\UserValidator;
use PHPUnit\Framework\TestCase;

/**
 * UserValidatorTest
 * 
 * Unit tests for UserValidator service
 * Created for PIDEV Sprint Testing - Unit Tests Workshop
 * 
 * Tests cover:
 * - Email validation (valid, invalid, empty)
 * - Password validation (valid, short, empty)
 * - Name validation (valid, empty, too short)
 * - Complete user validation
 */
class UserValidatorTest extends TestCase
{
    private UserValidator $validator;
    
    /**
     * Set up test environment before each test
     */
    protected function setUp(): void
    {
        $this->validator = new UserValidator();
    }
    
    /**
     * Test 1: Valid email should pass
     */
    public function testValidEmail(): void
    {
        $this->assertTrue($this->validator->validateEmail('test@example.com'));
    }
    
    /**
     * Test 2: Invalid email format should throw exception
     */
    public function testInvalidEmailFormat(): void
    {
        $this->expectException(\InvalidArgumentException::class);
        $this->expectExceptionMessage('Invalid email format');
        $this->validator->validateEmail('invalid-email');
    }
    
    /**
     * Test 3: Empty email should throw exception
     */
    public function testEmptyEmail(): void
    {
        $this->expectException(\InvalidArgumentException::class);
        $this->expectExceptionMessage('Email is required');
        $this->validator->validateEmail('');
    }
    
    /**
     * Test 4: Valid password should pass
     */
    public function testValidPassword(): void
    {
        $this->assertTrue($this->validator->validatePassword('ValidPass123'));
    }
    
    /**
     * Test 5: Short password should throw exception
     */
    public function testShortPassword(): void
    {
        $this->expectException(\InvalidArgumentException::class);
        $this->expectExceptionMessage('Password must be at least 8 characters');
        $this->validator->validatePassword('short');
    }
    
    /**
     * Test 6: Empty password should throw exception
     */
    public function testEmptyPassword(): void
    {
        $this->expectException(\InvalidArgumentException::class);
        $this->expectExceptionMessage('Password is required');
        $this->validator->validatePassword('');
    }
    
    /**
     * Test 7: Valid name should pass
     */
    public function testValidName(): void
    {
        $this->assertTrue($this->validator->validateName('John', 'First name'));
    }
    
    /**
     * Test 8: Empty name should throw exception
     */
    public function testEmptyName(): void
    {
        $this->expectException(\InvalidArgumentException::class);
        $this->expectExceptionMessage('First name is required');
        $this->validator->validateName('', 'First name');
    }
    
    /**
     * Test 9: Name too short should throw exception
     */
    public function testShortName(): void
    {
        $this->expectException(\InvalidArgumentException::class);
        $this->expectExceptionMessage('Last name must be at least 2 characters');
        $this->validator->validateName('A', 'Last name');
    }
    
    /**
     * Test 10: Valid complete user should pass
     */
    public function testValidUser(): void
    {
        $user = new User();
        $user->setEmail('john.doe@example.com');
        $user->setFirstName('John');
        $user->setLastName('Doe');
        
        $this->assertTrue($this->validator->validateUser($user));
    }
    
    /**
     * Test 11: User with invalid email should throw exception
     */
    public function testUserWithInvalidEmail(): void
    {
        $this->expectException(\InvalidArgumentException::class);
        $this->expectExceptionMessage('Invalid email format');
        
        $user = new User();
        $user->setEmail('invalid-email');
        $user->setFirstName('John');
        $user->setLastName('Doe');
        
        $this->validator->validateUser($user);
    }
    
    /**
     * Test 12: User with too short first name should throw exception
     */
    public function testUserWithShortFirstName(): void
    {
        $this->expectException(\InvalidArgumentException::class);
        $this->expectExceptionMessage('First name must be at least 2 characters');
        
        $user = new User();
        $user->setEmail('test@example.com');
        $user->setFirstName('J');
        $user->setLastName('Doe');
        
        $this->validator->validateUser($user);
    }
}
