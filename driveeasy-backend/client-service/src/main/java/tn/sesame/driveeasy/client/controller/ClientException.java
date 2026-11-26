package tn.sesame.driveeasy.client.controller;
class BadRequestException extends RuntimeException { BadRequestException(String m){super(m);} }
class NotFoundException extends RuntimeException { NotFoundException(String m){super(m);} }
class ConflictException extends RuntimeException { ConflictException(String m){super(m);} }
