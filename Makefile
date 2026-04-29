MVN ?= mvn
TEST_CLASS := $(word 2,$(MAKECMDGOALS))
TEST_METHOD := $(word 3,$(MAKECMDGOALS))

.PHONY: help test test-class test-method
.DEFAULT_GOAL := help

help:
	@echo "Available commands:"
	@echo "  make test                                  Run all tests"
	@echo "  make test-class TopicTest                  Run one test class"
	@echo "  make test-method TopicTest nameMustNotBeNull  Run one test method"

test:
	$(MVN) test

test-class:
	@if [ -z "$(TEST_CLASS)" ]; then \
		echo "Usage: make test-class <ClassName>"; \
		echo "Example: make test-class TopicTest"; \
		exit 2; \
	fi
	$(MVN) test -Dtest=$(TEST_CLASS)

test-method:
	@if [ -z "$(TEST_CLASS)" ] || [ -z "$(TEST_METHOD)" ]; then \
		echo "Usage: make test-method <ClassName> <methodName>"; \
		echo "Example: make test-method TopicTest nameMustNotBeNull"; \
		exit 2; \
	fi
	$(MVN) test -Dtest=$(TEST_CLASS)\#$(TEST_METHOD)

%:
	@:
