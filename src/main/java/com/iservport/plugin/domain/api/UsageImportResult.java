package com.iservport.plugin.domain.api;

/** Owner-only import processing summary; processing completion and period completeness are distinct. */
public record UsageImportResult(int batchId,String state,int records,int accepted,int pending,boolean periodComplete) {}
