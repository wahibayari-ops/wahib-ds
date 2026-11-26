package tn.sesame.driveeasy.location.controller;
class BadRequestException extends RuntimeException { BadRequestException(String m){super(m);} }
class ConflictException extends RuntimeException { ConflictException(String m){super(m);} }
class NotFoundException extends RuntimeException { NotFoundException(String m){super(m);} }
class InternalException extends RuntimeException { InternalException(String m){super(m);} }
