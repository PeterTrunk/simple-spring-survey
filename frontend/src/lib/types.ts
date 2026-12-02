// Survey structure
export interface TextField {
  type: 'text';
  id: string;
  label: string;
  required: boolean;
  maxLength: number;
}

export interface NumberField {
  type: 'number';
  id: string;
  label: string;
  required: boolean;
  min: number | null;
  max: number | null;
  integerOnly: boolean;
}

export interface SingleChoiceField {
  type: 'single_choice';
  id: string;
  label: string;
  required: boolean;
  options: string[];
  display: 'radio' | 'dropdown';
}

export interface MultiChoiceField {
  type: 'multi_choice';
  id: string;
  label: string;
  required: boolean;
  options: string[];
}

export type FieldDefinition = TextField | NumberField | SingleChoiceField | MultiChoiceField;
export type FieldType = FieldDefinition['type'];

export interface SurveyStructure {
  fields: FieldDefinition[];
}

// Response (a szerveren Map<String, Object>)
export type AnswerValue = string | number | string[];
export type Answers = Record<string, AnswerValue>;

// Survey
export interface SurveySummaryDto {
  id: number;
  shareCode: string;
  title: string;
  version: number;
  enabled: boolean;
  expired: boolean;
  hasPassword: boolean;
  expiresAt: string | null;
  maxResponses: number | null;
  responseCount: number;
  createdAt: string;
}

export interface SurveyViewDto {
  id: number;
  shareCode: string;
  title: string;
  description: string | null;
  thankYouMessage: string | null;
  structure: SurveyStructure;
  version: number;
  enabled: boolean;
  anonymous: boolean;
  hasPassword: boolean;
  expiresAt: string | null;
  maxResponses: number | null;
  responseCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface SurveyRequestDto {
  title: string;
  description: string | null;
  thankYouMessage: string | null;
  structure: SurveyStructure;
  password: string | null;
  anonymous: boolean;
  expiresAt: string | null;
  maxResponses: number | null;
}

// Fill
export interface FillSurveyDto {
  shareCode: string;
  title: string;
  description: string | null;
  structure: SurveyStructure;
  anonymous: boolean;
  open: boolean;
  closedReason: string | null;
  myAnswers: Answers | null;
  mySubmittedAt: string | null;
}

export interface SubmitResultDto {
  responseId: number;
  updated: boolean;
  thankYouMessage: string | null;
}

// Check response
export interface ResponseDetailDto {
  id: number;
  respondent: string | null; // anonim kérdőívnél null
  surveyVersion: number;
  structure: SurveyStructure; // a kitöltéskori szerkezet
  answers: Answers;
  submittedAt: string;
  updatedAt: string;
}

export interface MyResponseSummaryDto {
  id: number;
  surveyTitle: string;
  shareCode: string;
  submittedAt: string;
  updatedAt: string;
}