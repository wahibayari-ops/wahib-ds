package tn.sesame.driveeasy.vehicule.controller;

class BadRequestException extends RuntimeException { BadRequestException(String m) { super(m); } }
class ResourceNotFoundException extends RuntimeException { ResourceNotFoundException(String m) { super(m); } }
class ConflictException extends RuntimeException { ConflictException(String m) { super(m); } }
