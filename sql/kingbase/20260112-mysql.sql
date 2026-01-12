-- `flyflow`.`ACT_EVT_LOG` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_EVT_LOG`;

CREATE TABLE `flyflow`.`ACT_EVT_LOG` (
                                         `LOG_NR_` bigint NOT NULL,
                                         `TYPE_` text NULL,
                                         `PROC_DEF_ID_` text NULL,
                                         `PROC_INST_ID_` text NULL,
                                         `EXECUTION_ID_` text NULL,
                                         `TASK_ID_` text NULL,
                                         `TIME_STAMP_` timestamp NULL,
                                         `USER_ID_` text NULL,
                                         `DATA_` bytea NULL,
                                         `LOCK_OWNER_` text NULL,
                                         `LOCK_TIME_` timestamp NULL,
                                         `IS_PROCESSED_` smallint NULL,
                                         CONSTRAINT `ACT_EVT_LOG_pkey` PRIMARY KEY (LOG_NR_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_GE_BYTEARRAY` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_GE_BYTEARRAY`;

CREATE TABLE `flyflow`.`ACT_GE_BYTEARRAY` (
                                              `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`NAME_` text NULL,
	`DEPLOYMENT_ID_` text NULL,
	`BYTES_` bytea NULL,
	`GENERATED_` smallint NULL,
	CONSTRAINT `ACT_GE_BYTEARRAY_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_GE_PROPERTY` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_GE_PROPERTY`;

CREATE TABLE `flyflow`.`ACT_GE_PROPERTY` (
                                             `NAME_` character varying(64 char) NOT NULL,
	`VALUE_` text NULL,
	`REV_` integer NULL,
	CONSTRAINT `ACT_GE_PROPERTY_pkey` PRIMARY KEY (NAME_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_ACTINST` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_ACTINST`;

CREATE TABLE `flyflow`.`ACT_HI_ACTINST` (
                                            `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`PROC_DEF_ID_` text NULL,
	`PROC_INST_ID_` text NULL,
	`EXECUTION_ID_` text NULL,
	`ACT_ID_` text NULL,
	`TASK_ID_` text NULL,
	`CALL_PROC_INST_ID_` text NULL,
	`ACT_NAME_` text NULL,
	`ACT_TYPE_` text NULL,
	`ASSIGNEE_` text NULL,
	`START_TIME_` timestamp NULL,
	`END_TIME_` timestamp NULL,
	`TRANSACTION_ORDER_` integer NULL,
	`DURATION_` bigint NULL,
	`DELETE_REASON_` text NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_HI_ACTINST_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_ATTACHMENT` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_ATTACHMENT`;

CREATE TABLE `flyflow`.`ACT_HI_ATTACHMENT` (
                                               `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`USER_ID_` text NULL,
	`NAME_` text NULL,
	`DESCRIPTION_` text NULL,
	`TYPE_` text NULL,
	`TASK_ID_` text NULL,
	`PROC_INST_ID_` text NULL,
	`URL_` text NULL,
	`CONTENT_ID_` text NULL,
	`TIME_` timestamp NULL,
	CONSTRAINT `ACT_HI_ATTACHMENT_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_COMMENT` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_COMMENT`;

CREATE TABLE `flyflow`.`ACT_HI_COMMENT` (
                                            `ID_` character varying(64 char) NOT NULL,
	`TYPE_` text NULL,
	`TIME_` timestamp NULL,
	`USER_ID_` text NULL,
	`TASK_ID_` text NULL,
	`PROC_INST_ID_` text NULL,
	`ACTION_` text NULL,
	`MESSAGE_` text NULL,
	`FULL_MSG_` bytea NULL,
	CONSTRAINT `ACT_HI_COMMENT_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_DETAIL` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_DETAIL`;

CREATE TABLE `flyflow`.`ACT_HI_DETAIL` (
                                           `ID_` character varying(64 char) NOT NULL,
	`TYPE_` text NULL,
	`PROC_INST_ID_` text NULL,
	`EXECUTION_ID_` text NULL,
	`TASK_ID_` text NULL,
	`ACT_INST_ID_` text NULL,
	`NAME_` text NULL,
	`VAR_TYPE_` text NULL,
	`REV_` integer NULL,
	`TIME_` timestamp NULL,
	`BYTEARRAY_ID_` text NULL,
	`DOUBLE_` double precision NULL,
	`LONG_` bigint NULL,
	`TEXT_` text NULL,
	`TEXT2_` text NULL,
	CONSTRAINT `ACT_HI_DETAIL_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_ENTITYLINK` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_ENTITYLINK`;

CREATE TABLE `flyflow`.`ACT_HI_ENTITYLINK` (
                                               `ID_` character varying(64 char) NOT NULL,
	`LINK_TYPE_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`PARENT_ELEMENT_ID_` text NULL,
	`REF_SCOPE_ID_` text NULL,
	`REF_SCOPE_TYPE_` text NULL,
	`REF_SCOPE_DEFINITION_ID_` text NULL,
	`ROOT_SCOPE_ID_` text NULL,
	`ROOT_SCOPE_TYPE_` text NULL,
	`HIERARCHY_TYPE_` text NULL,
	CONSTRAINT `ACT_HI_ENTITYLINK_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_IDENTITYLINK` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_IDENTITYLINK`;

CREATE TABLE `flyflow`.`ACT_HI_IDENTITYLINK` (
                                                 `ID_` character varying(64 char) NOT NULL,
	`GROUP_ID_` text NULL,
	`TYPE_` text NULL,
	`USER_ID_` text NULL,
	`TASK_ID_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`PROC_INST_ID_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	CONSTRAINT `ACT_HI_IDENTITYLINK_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_PROCINST` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_PROCINST`;

CREATE TABLE `flyflow`.`ACT_HI_PROCINST` (
                                             `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`PROC_INST_ID_` text NULL,
	`BUSINESS_KEY_` text NULL,
	`PROC_DEF_ID_` text NULL,
	`START_TIME_` timestamp NULL,
	`END_TIME_` timestamp NULL,
	`DURATION_` bigint NULL,
	`START_USER_ID_` text NULL,
	`START_ACT_ID_` text NULL,
	`END_ACT_ID_` text NULL,
	`SUPER_PROCESS_INSTANCE_ID_` text NULL,
	`DELETE_REASON_` text NULL,
	`TENANT_ID_` text NULL,
	`NAME_` text NULL,
	`CALLBACK_ID_` text NULL,
	`CALLBACK_TYPE_` text NULL,
	`REFERENCE_ID_` text NULL,
	`REFERENCE_TYPE_` text NULL,
	`PROPAGATED_STAGE_INST_ID_` text NULL,
	`BUSINESS_STATUS_` text NULL,
	CONSTRAINT `ACT_HI_PROCINST_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_TASKINST` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_TASKINST`;

CREATE TABLE `flyflow`.`ACT_HI_TASKINST` (
                                             `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`PROC_DEF_ID_` text NULL,
	`TASK_DEF_ID_` text NULL,
	`TASK_DEF_KEY_` text NULL,
	`PROC_INST_ID_` text NULL,
	`EXECUTION_ID_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`PROPAGATED_STAGE_INST_ID_` text NULL,
	`NAME_` text NULL,
	`PARENT_TASK_ID_` text NULL,
	`DESCRIPTION_` text NULL,
	`OWNER_` text NULL,
	`ASSIGNEE_` text NULL,
	`START_TIME_` timestamp NULL,
	`CLAIM_TIME_` timestamp NULL,
	`END_TIME_` timestamp NULL,
	`DURATION_` bigint NULL,
	`DELETE_REASON_` text NULL,
	`PRIORITY_` integer NULL,
	`DUE_DATE_` timestamp NULL,
	`FORM_KEY_` text NULL,
	`CATEGORY_` text NULL,
	`TENANT_ID_` text NULL,
	`LAST_UPDATED_TIME_` timestamp NULL,
	CONSTRAINT `ACT_HI_TASKINST_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_TSK_LOG` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_TSK_LOG`;

CREATE TABLE `flyflow`.`ACT_HI_TSK_LOG` (
                                            `ID_` bigint NOT NULL,
                                            `TYPE_` text NULL,
                                            `TASK_ID_` text NULL,
                                            `TIME_STAMP_` timestamp NULL,
                                            `USER_ID_` text NULL,
                                            `DATA_` text NULL,
                                            `EXECUTION_ID_` text NULL,
                                            `PROC_INST_ID_` text NULL,
                                            `PROC_DEF_ID_` text NULL,
                                            `SCOPE_ID_` text NULL,
                                            `SCOPE_DEFINITION_ID_` text NULL,
                                            `SUB_SCOPE_ID_` text NULL,
                                            `SCOPE_TYPE_` text NULL,
                                            `TENANT_ID_` text NULL,
                                            CONSTRAINT `ACT_HI_TSK_LOG_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_HI_VARINST` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_HI_VARINST`;

CREATE TABLE `flyflow`.`ACT_HI_VARINST` (
                                            `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`PROC_INST_ID_` text NULL,
	`EXECUTION_ID_` text NULL,
	`TASK_ID_` text NULL,
	`NAME_` text NULL,
	`VAR_TYPE_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`BYTEARRAY_ID_` text NULL,
	`DOUBLE_` double precision NULL,
	`LONG_` bigint NULL,
	`TEXT_` text NULL,
	`TEXT2_` text NULL,
	`META_INFO_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`LAST_UPDATED_TIME_` timestamp NULL,
	CONSTRAINT `ACT_HI_VARINST_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_PROCDEF_INFO` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_PROCDEF_INFO`;

CREATE TABLE `flyflow`.`ACT_PROCDEF_INFO` (
                                              `ID_` character varying(64 char) NOT NULL,
	`PROC_DEF_ID_` text NULL,
	`REV_` integer NULL,
	`INFO_JSON_ID_` text NULL,
	CONSTRAINT `ACT_PROCDEF_INFO_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RE_DEPLOYMENT` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RE_DEPLOYMENT`;

CREATE TABLE `flyflow`.`ACT_RE_DEPLOYMENT` (
                                               `ID_` character varying(64 char) NOT NULL,
	`NAME_` text NULL,
	`CATEGORY_` text NULL,
	`KEY_` text NULL,
	`TENANT_ID_` text NULL,
	`DEPLOY_TIME_` timestamp NULL,
	`DERIVED_FROM_` text NULL,
	`DERIVED_FROM_ROOT_` text NULL,
	`PARENT_DEPLOYMENT_ID_` text NULL,
	`ENGINE_VERSION_` text NULL,
	CONSTRAINT `ACT_RE_DEPLOYMENT_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RE_MODEL` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RE_MODEL`;

CREATE TABLE `flyflow`.`ACT_RE_MODEL` (
                                          `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`NAME_` text NULL,
	`KEY_` text NULL,
	`CATEGORY_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`LAST_UPDATE_TIME_` timestamp NULL,
	`VERSION_` integer NULL,
	`META_INFO_` text NULL,
	`DEPLOYMENT_ID_` text NULL,
	`EDITOR_SOURCE_VALUE_ID_` text NULL,
	`EDITOR_SOURCE_EXTRA_VALUE_ID_` text NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_RE_MODEL_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RE_PROCDEF` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RE_PROCDEF`;

CREATE TABLE `flyflow`.`ACT_RE_PROCDEF` (
                                            `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`CATEGORY_` text NULL,
	`NAME_` text NULL,
	`KEY_` text NULL,
	`VERSION_` integer NULL,
	`DEPLOYMENT_ID_` text NULL,
	`RESOURCE_NAME_` text NULL,
	`DGRM_RESOURCE_NAME_` text NULL,
	`DESCRIPTION_` text NULL,
	`HAS_START_FORM_KEY_` smallint NULL,
	`HAS_GRAPHICAL_NOTATION_` smallint NULL,
	`SUSPENSION_STATE_` integer NULL,
	`TENANT_ID_` text NULL,
	`ENGINE_VERSION_` text NULL,
	`DERIVED_FROM_` text NULL,
	`DERIVED_FROM_ROOT_` text NULL,
	`DERIVED_VERSION_` integer NULL,
	CONSTRAINT `ACT_RE_PROCDEF_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_ACTINST` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_ACTINST`;

CREATE TABLE `flyflow`.`ACT_RU_ACTINST` (
                                            `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`PROC_DEF_ID_` text NULL,
	`PROC_INST_ID_` text NULL,
	`EXECUTION_ID_` text NULL,
	`ACT_ID_` text NULL,
	`TASK_ID_` text NULL,
	`CALL_PROC_INST_ID_` text NULL,
	`ACT_NAME_` text NULL,
	`ACT_TYPE_` text NULL,
	`ASSIGNEE_` text NULL,
	`START_TIME_` timestamp NULL,
	`END_TIME_` timestamp NULL,
	`DURATION_` bigint NULL,
	`TRANSACTION_ORDER_` integer NULL,
	`DELETE_REASON_` text NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_RU_ACTINST_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_DEADLETTER_JOB` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_DEADLETTER_JOB`;

CREATE TABLE `flyflow`.`ACT_RU_DEADLETTER_JOB` (
                                                   `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`CATEGORY_` text NULL,
	`TYPE_` text NULL,
	`EXCLUSIVE_` smallint NULL,
	`EXECUTION_ID_` text NULL,
	`PROCESS_INSTANCE_ID_` text NULL,
	`PROC_DEF_ID_` text NULL,
	`ELEMENT_ID_` text NULL,
	`ELEMENT_NAME_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`CORRELATION_ID_` text NULL,
	`EXCEPTION_STACK_ID_` text NULL,
	`EXCEPTION_MSG_` text NULL,
	`DUEDATE_` timestamp NULL,
	`REPEAT_` text NULL,
	`HANDLER_TYPE_` text NULL,
	`HANDLER_CFG_` text NULL,
	`CUSTOM_VALUES_ID_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_RU_DEADLETTER_JOB_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_ENTITYLINK` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_ENTITYLINK`;

CREATE TABLE `flyflow`.`ACT_RU_ENTITYLINK` (
                                               `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`CREATE_TIME_` timestamp NULL,
	`LINK_TYPE_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`PARENT_ELEMENT_ID_` text NULL,
	`REF_SCOPE_ID_` text NULL,
	`REF_SCOPE_TYPE_` text NULL,
	`REF_SCOPE_DEFINITION_ID_` text NULL,
	`ROOT_SCOPE_ID_` text NULL,
	`ROOT_SCOPE_TYPE_` text NULL,
	`HIERARCHY_TYPE_` text NULL,
	CONSTRAINT `ACT_RU_ENTITYLINK_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_EVENT_SUBSCR` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_EVENT_SUBSCR`;

CREATE TABLE `flyflow`.`ACT_RU_EVENT_SUBSCR` (
                                                 `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`EVENT_TYPE_` text NULL,
	`EVENT_NAME_` text NULL,
	`EXECUTION_ID_` text NULL,
	`PROC_INST_ID_` text NULL,
	`ACTIVITY_ID_` text NULL,
	`CONFIGURATION_` text NULL,
	`CREATED_` timestamp NULL,
	`PROC_DEF_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_ID_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`LOCK_TIME_` timestamp NULL,
	`LOCK_OWNER_` text NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_RU_EVENT_SUBSCR_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_EXECUTION` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_EXECUTION`;

CREATE TABLE `flyflow`.`ACT_RU_EXECUTION` (
                                              `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`PROC_INST_ID_` text NULL,
	`BUSINESS_KEY_` text NULL,
	`PARENT_ID_` text NULL,
	`PROC_DEF_ID_` text NULL,
	`SUPER_EXEC_` text NULL,
	`ROOT_PROC_INST_ID_` text NULL,
	`ACT_ID_` text NULL,
	`IS_ACTIVE_` smallint NULL,
	`IS_CONCURRENT_` smallint NULL,
	`IS_SCOPE_` smallint NULL,
	`IS_EVENT_SCOPE_` smallint NULL,
	`IS_MI_ROOT_` smallint NULL,
	`SUSPENSION_STATE_` integer NULL,
	`CACHED_ENT_STATE_` integer NULL,
	`TENANT_ID_` text NULL,
	`NAME_` text NULL,
	`START_ACT_ID_` text NULL,
	`START_TIME_` timestamp NULL,
	`START_USER_ID_` text NULL,
	`LOCK_TIME_` timestamp NULL,
	`LOCK_OWNER_` text NULL,
	`IS_COUNT_ENABLED_` smallint NULL,
	`EVT_SUBSCR_COUNT_` integer NULL,
	`TASK_COUNT_` integer NULL,
	`JOB_COUNT_` integer NULL,
	`TIMER_JOB_COUNT_` integer NULL,
	`SUSP_JOB_COUNT_` integer NULL,
	`DEADLETTER_JOB_COUNT_` integer NULL,
	`EXTERNAL_WORKER_JOB_COUNT_` integer NULL,
	`VAR_COUNT_` integer NULL,
	`ID_LINK_COUNT_` integer NULL,
	`CALLBACK_ID_` text NULL,
	`CALLBACK_TYPE_` text NULL,
	`REFERENCE_ID_` text NULL,
	`REFERENCE_TYPE_` text NULL,
	`PROPAGATED_STAGE_INST_ID_` text NULL,
	`BUSINESS_STATUS_` text NULL,
	CONSTRAINT `ACT_RU_EXECUTION_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_EXTERNAL_JOB` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_EXTERNAL_JOB`;

CREATE TABLE `flyflow`.`ACT_RU_EXTERNAL_JOB` (
                                                 `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`CATEGORY_` text NULL,
	`TYPE_` text NULL,
	`LOCK_EXP_TIME_` timestamp NULL,
	`LOCK_OWNER_` text NULL,
	`EXCLUSIVE_` smallint NULL,
	`EXECUTION_ID_` text NULL,
	`PROCESS_INSTANCE_ID_` text NULL,
	`PROC_DEF_ID_` text NULL,
	`ELEMENT_ID_` text NULL,
	`ELEMENT_NAME_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`CORRELATION_ID_` text NULL,
	`RETRIES_` integer NULL,
	`EXCEPTION_STACK_ID_` text NULL,
	`EXCEPTION_MSG_` text NULL,
	`DUEDATE_` timestamp NULL,
	`REPEAT_` text NULL,
	`HANDLER_TYPE_` text NULL,
	`HANDLER_CFG_` text NULL,
	`CUSTOM_VALUES_ID_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_RU_EXTERNAL_JOB_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_HISTORY_JOB` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_HISTORY_JOB`;

CREATE TABLE `flyflow`.`ACT_RU_HISTORY_JOB` (
                                                `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`LOCK_EXP_TIME_` timestamp NULL,
	`LOCK_OWNER_` text NULL,
	`RETRIES_` integer NULL,
	`EXCEPTION_STACK_ID_` text NULL,
	`EXCEPTION_MSG_` text NULL,
	`HANDLER_TYPE_` text NULL,
	`HANDLER_CFG_` text NULL,
	`CUSTOM_VALUES_ID_` text NULL,
	`ADV_HANDLER_CFG_ID_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`SCOPE_TYPE_` text NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_RU_HISTORY_JOB_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_IDENTITYLINK` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_IDENTITYLINK`;

CREATE TABLE `flyflow`.`ACT_RU_IDENTITYLINK` (
                                                 `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`GROUP_ID_` text NULL,
	`TYPE_` text NULL,
	`USER_ID_` text NULL,
	`TASK_ID_` text NULL,
	`PROC_INST_ID_` text NULL,
	`PROC_DEF_ID_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	CONSTRAINT `ACT_RU_IDENTITYLINK_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_JOB` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_JOB`;

CREATE TABLE `flyflow`.`ACT_RU_JOB` (
                                        `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`CATEGORY_` text NULL,
	`TYPE_` text NULL,
	`LOCK_EXP_TIME_` timestamp NULL,
	`LOCK_OWNER_` text NULL,
	`EXCLUSIVE_` smallint NULL,
	`EXECUTION_ID_` text NULL,
	`PROCESS_INSTANCE_ID_` text NULL,
	`PROC_DEF_ID_` text NULL,
	`ELEMENT_ID_` text NULL,
	`ELEMENT_NAME_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`CORRELATION_ID_` text NULL,
	`RETRIES_` integer NULL,
	`EXCEPTION_STACK_ID_` text NULL,
	`EXCEPTION_MSG_` text NULL,
	`DUEDATE_` timestamp NULL,
	`REPEAT_` text NULL,
	`HANDLER_TYPE_` text NULL,
	`HANDLER_CFG_` text NULL,
	`CUSTOM_VALUES_ID_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_RU_JOB_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_SUSPENDED_JOB` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_SUSPENDED_JOB`;

CREATE TABLE `flyflow`.`ACT_RU_SUSPENDED_JOB` (
                                                  `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`CATEGORY_` text NULL,
	`TYPE_` text NULL,
	`EXCLUSIVE_` smallint NULL,
	`EXECUTION_ID_` text NULL,
	`PROCESS_INSTANCE_ID_` text NULL,
	`PROC_DEF_ID_` text NULL,
	`ELEMENT_ID_` text NULL,
	`ELEMENT_NAME_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`CORRELATION_ID_` text NULL,
	`RETRIES_` integer NULL,
	`EXCEPTION_STACK_ID_` text NULL,
	`EXCEPTION_MSG_` text NULL,
	`DUEDATE_` timestamp NULL,
	`REPEAT_` text NULL,
	`HANDLER_TYPE_` text NULL,
	`HANDLER_CFG_` text NULL,
	`CUSTOM_VALUES_ID_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_RU_SUSPENDED_JOB_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_TASK` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_TASK`;

CREATE TABLE `flyflow`.`ACT_RU_TASK` (
                                         `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`EXECUTION_ID_` text NULL,
	`PROC_INST_ID_` text NULL,
	`PROC_DEF_ID_` text NULL,
	`TASK_DEF_ID_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`PROPAGATED_STAGE_INST_ID_` text NULL,
	`NAME_` text NULL,
	`PARENT_TASK_ID_` text NULL,
	`DESCRIPTION_` text NULL,
	`TASK_DEF_KEY_` text NULL,
	`OWNER_` text NULL,
	`ASSIGNEE_` text NULL,
	`DELEGATION_` text NULL,
	`PRIORITY_` integer NULL,
	`CREATE_TIME_` timestamp NULL,
	`DUE_DATE_` timestamp NULL,
	`CATEGORY_` text NULL,
	`SUSPENSION_STATE_` integer NULL,
	`TENANT_ID_` text NULL,
	`FORM_KEY_` text NULL,
	`CLAIM_TIME_` timestamp NULL,
	`IS_COUNT_ENABLED_` smallint NULL,
	`VAR_COUNT_` integer NULL,
	`ID_LINK_COUNT_` integer NULL,
	`SUB_TASK_COUNT_` integer NULL,
	CONSTRAINT `ACT_RU_TASK_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_TIMER_JOB` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_TIMER_JOB`;

CREATE TABLE `flyflow`.`ACT_RU_TIMER_JOB` (
                                              `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`CATEGORY_` text NULL,
	`TYPE_` text NULL,
	`LOCK_EXP_TIME_` timestamp NULL,
	`LOCK_OWNER_` text NULL,
	`EXCLUSIVE_` smallint NULL,
	`EXECUTION_ID_` text NULL,
	`PROCESS_INSTANCE_ID_` text NULL,
	`PROC_DEF_ID_` text NULL,
	`ELEMENT_ID_` text NULL,
	`ELEMENT_NAME_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SCOPE_DEFINITION_ID_` text NULL,
	`CORRELATION_ID_` text NULL,
	`RETRIES_` integer NULL,
	`EXCEPTION_STACK_ID_` text NULL,
	`EXCEPTION_MSG_` text NULL,
	`DUEDATE_` timestamp NULL,
	`REPEAT_` text NULL,
	`HANDLER_TYPE_` text NULL,
	`HANDLER_CFG_` text NULL,
	`CUSTOM_VALUES_ID_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `ACT_RU_TIMER_JOB_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`ACT_RU_VARIABLE` definition

-- Drop table

-- DROP TABLE `flyflow`.`ACT_RU_VARIABLE`;

CREATE TABLE `flyflow`.`ACT_RU_VARIABLE` (
                                             `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`TYPE_` text NULL,
	`NAME_` text NULL,
	`EXECUTION_ID_` text NULL,
	`PROC_INST_ID_` text NULL,
	`TASK_ID_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`BYTEARRAY_ID_` text NULL,
	`DOUBLE_` double precision NULL,
	`LONG_` bigint NULL,
	`TEXT_` text NULL,
	`TEXT2_` text NULL,
	`META_INFO_` text NULL,
	CONSTRAINT `ACT_RU_VARIABLE_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`FLW_CHANNEL_DEFINITION` definition

-- Drop table

-- DROP TABLE `flyflow`.`FLW_CHANNEL_DEFINITION`;

CREATE TABLE `flyflow`.`FLW_CHANNEL_DEFINITION` (
                                                    `ID_` character varying(255 char) NOT NULL,
	`NAME_` text NULL,
	`VERSION_` integer NULL,
	`KEY_` text NULL,
	`CATEGORY_` text NULL,
	`DEPLOYMENT_ID_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`TENANT_ID_` text NULL,
	`RESOURCE_NAME_` text NULL,
	`DESCRIPTION_` text NULL,
	`TYPE_` text NULL,
	`IMPLEMENTATION_` text NULL,
	CONSTRAINT `FLW_CHANNEL_DEFINITION_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`FLW_EVENT_DEFINITION` definition

-- Drop table

-- DROP TABLE `flyflow`.`FLW_EVENT_DEFINITION`;

CREATE TABLE `flyflow`.`FLW_EVENT_DEFINITION` (
                                                  `ID_` character varying(255 char) NOT NULL,
	`NAME_` text NULL,
	`VERSION_` integer NULL,
	`KEY_` text NULL,
	`CATEGORY_` text NULL,
	`DEPLOYMENT_ID_` text NULL,
	`TENANT_ID_` text NULL,
	`RESOURCE_NAME_` text NULL,
	`DESCRIPTION_` text NULL,
	CONSTRAINT `FLW_EVENT_DEFINITION_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`FLW_EVENT_DEPLOYMENT` definition

-- Drop table

-- DROP TABLE `flyflow`.`FLW_EVENT_DEPLOYMENT`;

CREATE TABLE `flyflow`.`FLW_EVENT_DEPLOYMENT` (
                                                  `ID_` character varying(255 char) NOT NULL,
	`NAME_` text NULL,
	`CATEGORY_` text NULL,
	`DEPLOY_TIME_` timestamp NULL,
	`TENANT_ID_` text NULL,
	`PARENT_DEPLOYMENT_ID_` text NULL,
	CONSTRAINT `FLW_EVENT_DEPLOYMENT_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`FLW_EVENT_RESOURCE` definition

-- Drop table

-- DROP TABLE `flyflow`.`FLW_EVENT_RESOURCE`;

CREATE TABLE `flyflow`.`FLW_EVENT_RESOURCE` (
                                                `ID_` character varying(255 char) NOT NULL,
	`NAME_` text NULL,
	`DEPLOYMENT_ID_` text NULL,
	`RESOURCE_BYTES_` bytea NULL,
	CONSTRAINT `FLW_EVENT_RESOURCE_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`FLW_EV_DATABASECHANGELOG` definition

-- Drop table

-- DROP TABLE `flyflow`.`FLW_EV_DATABASECHANGELOG`;

CREATE TABLE `flyflow`.`FLW_EV_DATABASECHANGELOG` (
                                                      `ID` text NULL,
                                                      `AUTHOR` text NULL,
                                                      `FILENAME` text NULL,
                                                      `DATEEXECUTED` timestamp NULL,
                                                      `ORDEREXECUTED` integer NULL,
                                                      `EXECTYPE` text NULL,
                                                      `MD5SUM` text NULL,
                                                      `DESCRIPTION` text NULL,
                                                      `COMMENTS` text NULL,
                                                      `TAG` text NULL,
                                                      `LIQUIBASE` text NULL,
                                                      `CONTEXTS` text NULL,
                                                      `LABELS` text NULL,
                                                      `DEPLOYMENT_ID` text NULL
)TABLESPACE sys_default;


-- `flyflow`.`FLW_EV_DATABASECHANGELOGLOCK` definition

-- Drop table

-- DROP TABLE `flyflow`.`FLW_EV_DATABASECHANGELOGLOCK`;

CREATE TABLE `flyflow`.`FLW_EV_DATABASECHANGELOGLOCK` (
                                                          `ID` bigint NOT NULL,
                                                          `LOCKED` smallint NULL,
                                                          `LOCKGRANTED` timestamp NULL,
                                                          `LOCKEDBY` text NULL,
                                                          CONSTRAINT `FLW_EV_DATABASECHANGELOGLOCK_pkey` PRIMARY KEY (ID)
)TABLESPACE sys_default;


-- `flyflow`.`FLW_RU_BATCH` definition

-- Drop table

-- DROP TABLE `flyflow`.`FLW_RU_BATCH`;

CREATE TABLE `flyflow`.`FLW_RU_BATCH` (
                                          `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`TYPE_` text NULL,
	`SEARCH_KEY_` text NULL,
	`SEARCH_KEY2_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`COMPLETE_TIME_` timestamp NULL,
	`STATUS_` text NULL,
	`BATCH_DOC_ID_` text NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `FLW_RU_BATCH_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`FLW_RU_BATCH_PART` definition

-- Drop table

-- DROP TABLE `flyflow`.`FLW_RU_BATCH_PART`;

CREATE TABLE `flyflow`.`FLW_RU_BATCH_PART` (
                                               `ID_` character varying(64 char) NOT NULL,
	`REV_` integer NULL,
	`BATCH_ID_` text NULL,
	`TYPE_` text NULL,
	`SCOPE_ID_` text NULL,
	`SUB_SCOPE_ID_` text NULL,
	`SCOPE_TYPE_` text NULL,
	`SEARCH_KEY_` text NULL,
	`SEARCH_KEY2_` text NULL,
	`CREATE_TIME_` timestamp NULL,
	`COMPLETE_TIME_` timestamp NULL,
	`STATUS_` text NULL,
	`RESULT_DOC_ID_` text NULL,
	`TENANT_ID_` text NULL,
	CONSTRAINT `FLW_RU_BATCH_PART_pkey` PRIMARY KEY (ID_)
)TABLESPACE sys_default;


-- `flyflow`.`flyflow_agent_user` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_agent_user`;

CREATE TABLE `flyflow`.`flyflow_agent_user` (
                                                `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`user_id_col` text NULL,
	`target_user_id_col` text NULL,
	`status_col` integer NULL,
	`tenant_id` text NULL,
	`start_date_col` timestamp NULL,
	`end_date_col` timestamp NULL,
	`user_content_col` text NULL,
	`target_user_content_col` text NULL,
	CONSTRAINT `flyflow_agent_user_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_agent_user` COMMENT '代理用户';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `user_id_col` COMMENT '被代理人id';
ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `target_user_id_col` COMMENT '代理人id';
ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `status_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `start_date_col` COMMENT '生效开始日期';
ALTER TABLE `flyflow`.`flyflow_agent_user` MODIFY `end_date_col` COMMENT '生效结束日期';


-- `flyflow`.`flyflow_api_log` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_api_log`;

CREATE TABLE `flyflow`.`flyflow_api_log` (
                                             `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`node_id_col` text NULL,
	`user_id_col` text NULL,
	`task_id_col` text NULL,
	`unique_id_col` text NULL,
	`tenant_id` text NULL,
	`title_col` text NULL,
	`desc_col` text NULL,
	`platform_name_col` text NULL,
	`ip_col` text NULL,
	`os_col` text NULL,
	`os_version_col` text NULL,
	`browser_name_col` text NULL,
	`success_col` smallint NULL,
	`trace_id_col` text NULL,
	CONSTRAINT `flyflow_api_log_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_api_log` COMMENT 'api记录日志';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `node_id_col` COMMENT '节点id';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `user_id_col` COMMENT ' 用户id';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `task_id_col` COMMENT ' 任务id';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `unique_id_col` COMMENT '流程唯一标识';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `title_col` COMMENT '标题';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `desc_col` COMMENT '描述';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `platform_name_col` COMMENT '平台';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `ip_col` COMMENT '接口请求ip地址';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `os_col` COMMENT '操作系统';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `os_version_col` COMMENT '操作系统版本';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `browser_name_col` COMMENT '浏览器版本';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `success_col` COMMENT '是否成功了';
ALTER TABLE `flyflow`.`flyflow_api_log` MODIFY `trace_id_col` COMMENT '链路追踪id';


-- `flyflow`.`flyflow_corp_cert` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_corp_cert`;

CREATE TABLE `flyflow`.`flyflow_corp_cert` (
                                               `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NOT NULL,
	`update_time` timestamp NULL,
	`seal_type_col` text NULL,
	`corp_name_col` text NULL,
	`admin_col` text NULL,
	`admin_id_col` text NULL,
	`tenant_id` text NULL,
	`top_text_col` text NULL,
	`middle_text_col` text NULL,
	`cert_subject_col` text NULL,
	`cert_password_col` text NULL,
	`unique_code_col` text NULL,
	`cert_sn_col` text NULL,
	`pfx_col` text NULL,
	`effect_start_time_col` timestamp NULL,
	`effect_end_time_col` timestamp NULL,
	`url_col` text NULL,
	`type_col` integer NULL,
	CONSTRAINT `flyflow_corp_cert_pkey` PRIMARY KEY (id, create_time)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_corp_cert` COMMENT '企业签章';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `seal_type_col` COMMENT '印章类型';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `corp_name_col` COMMENT '企业名称';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `admin_col` COMMENT '印章管理员id';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `admin_id_col` COMMENT '印章管理员id';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `top_text_col` COMMENT '印章顶部文字';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `middle_text_col` COMMENT '印章中间文字';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `cert_subject_col` COMMENT '证书主题';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `cert_password_col` COMMENT '证书密码';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `unique_code_col` COMMENT '证书唯一编码';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `cert_sn_col` COMMENT '证书序列化';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `pfx_col` COMMENT '文件内容';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `effect_start_time_col` COMMENT '证书生效开始日期';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `effect_end_time_col` COMMENT '证书生效结束日期';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `url_col` COMMENT '印章图片地址';
ALTER TABLE `flyflow`.`flyflow_corp_cert` MODIFY `type_col` COMMENT '1生成2上传';


-- `flyflow`.`flyflow_dept` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_dept`;

CREATE TABLE `flyflow`.`flyflow_dept` (
                                          `id` character varying(50 char) NOT NULL,
	`name_col` text NULL,
	`parent_id_col` text NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NOT NULL,
	`update_time` timestamp NULL,
	`status_col` integer NULL,
	`sort_col` integer NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_dept_pkey` PRIMARY KEY (id, create_time)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_dept` COMMENT '部门表';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_dept` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_dept` MODIFY `name_col` COMMENT '部门名';
ALTER TABLE `flyflow`.`flyflow_dept` MODIFY `parent_id_col` COMMENT '上级部门id';
ALTER TABLE `flyflow`.`flyflow_dept` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_dept` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_dept` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_dept` MODIFY `sort_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_dept` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_dept_leader` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_dept_leader`;

CREATE TABLE `flyflow`.`flyflow_dept_leader` (
                                                 `id` character varying(50 char) NOT NULL,
	`dept_id_col` text NULL,
	`del_flag` smallint NULL,
	`user_id_col` text NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_dept_leader_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_dept_leader` COMMENT '部门-主管表';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_dept_leader` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_dept_leader` MODIFY `dept_id_col` COMMENT '部门id';
ALTER TABLE `flyflow`.`flyflow_dept_leader` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_dept_leader` MODIFY `user_id_col` COMMENT '主管user_id';
ALTER TABLE `flyflow`.`flyflow_dept_leader` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_dept_leader` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_dept_leader` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_dept_user` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_dept_user`;

CREATE TABLE `flyflow`.`flyflow_dept_user` (
                                               `id` character varying(50 char) NOT NULL,
	`dept_id_col` text NULL,
	`del_flag` smallint NULL,
	`user_id_col` text NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_dept_user_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_dept_user` COMMENT '部门-用户表';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_dept_user` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_dept_user` MODIFY `dept_id_col` COMMENT '部门id';
ALTER TABLE `flyflow`.`flyflow_dept_user` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_dept_user` MODIFY `user_id_col` COMMENT 'user_id';
ALTER TABLE `flyflow`.`flyflow_dept_user` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_dept_user` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_dept_user` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_dict` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_dict`;

CREATE TABLE `flyflow`.`flyflow_dict` (
                                          `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`remark_col` text NULL,
	`status_col` integer NULL,
	`tenant_id` text NULL,
	`type_code_col` text NULL,
	`value_col` text NULL,
	`sort_col` integer NULL,
	`parent_value_col` text NULL,
	CONSTRAINT `flyflow_dict_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_dict` COMMENT '字典数据';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `name_col` COMMENT '名字';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `remark_col` COMMENT '备注';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `status_col` COMMENT '状态';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `type_code_col` COMMENT '字典类型编码';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `value_col` COMMENT '字典值';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `sort_col` COMMENT '排序';
ALTER TABLE `flyflow`.`flyflow_dict` MODIFY `parent_value_col` COMMENT '上级字典';


-- `flyflow`.`flyflow_dict_type` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_dict_type`;

CREATE TABLE `flyflow`.`flyflow_dict_type` (
                                               `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`remark_col` text NULL,
	`code_col` text NULL,
	`status_col` integer NULL,
	`tenant_id` text NULL,
	`data_type_col` text NULL,
	CONSTRAINT `flyflow_dict_type_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_dict_type` COMMENT '字典类型';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_dict_type` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_dict_type` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_dict_type` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_dict_type` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_dict_type` MODIFY `name_col` COMMENT '名字';
ALTER TABLE `flyflow`.`flyflow_dict_type` MODIFY `remark_col` COMMENT '备注';
ALTER TABLE `flyflow`.`flyflow_dict_type` MODIFY `status_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_dict_type` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_dict_type` MODIFY `data_type_col` COMMENT '数据类型 普通列表list  树形tree';


-- `flyflow`.`flyflow_external_tenant_config` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_external_tenant_config`;

CREATE TABLE `flyflow`.`flyflow_external_tenant_config` (
                                                            `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`external_tenant_id_col` text NULL,
	`status_col` integer NULL,
	`tenant_id` text NULL,
	`task_recipient_id_col` text NULL,
	`task_recipient_info_col` text NULL,
	CONSTRAINT `flyflow_external_tenant_config_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_external_tenant_config` COMMENT '外部租户配置';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_external_tenant_config` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_external_tenant_config` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_external_tenant_config` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_external_tenant_config` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_external_tenant_config` MODIFY `external_tenant_id_col` COMMENT '外部租户id';
ALTER TABLE `flyflow`.`flyflow_external_tenant_config` MODIFY `status_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_external_tenant_config` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_external_tenant_config` MODIFY `task_recipient_id_col` COMMENT '外部任务对接人id';
ALTER TABLE `flyflow`.`flyflow_external_tenant_config` MODIFY `task_recipient_info_col` COMMENT '外部任务对接人信息  包括id和姓名';


-- `flyflow`.`flyflow_label` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_label`;

CREATE TABLE `flyflow`.`flyflow_label` (
                                           `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`key_col` text NULL,
	`tenant_id` text NULL,
	`label_group_key_col` text NULL,
	CONSTRAINT `flyflow_label_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_label` COMMENT '标签';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_label` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_label` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_label` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_label` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_label` MODIFY `name_col` COMMENT '名字';
ALTER TABLE `flyflow`.`flyflow_label` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_label` MODIFY `label_group_key_col` COMMENT '标签组key';


-- `flyflow`.`flyflow_label_group` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_label_group`;

CREATE TABLE `flyflow`.`flyflow_label_group` (
                                                 `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`key_col` text NULL,
	`status_col` integer NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_label_group_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_label_group` COMMENT '标签组';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_label_group` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_label_group` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_label_group` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_label_group` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_label_group` MODIFY `name_col` COMMENT '名字';
ALTER TABLE `flyflow`.`flyflow_label_group` MODIFY `status_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_label_group` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_menu_template` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_menu_template`;

CREATE TABLE `flyflow`.`flyflow_menu_template` (
                                                   `id` character varying(50 char) NOT NULL,
	`parent_id_col` text NULL,
	`name_col` text NULL,
	`type_col` smallint NULL,
	`path_col` text NULL,
	`component_col` text NULL,
	`perm_col` text NULL,
	`unique_id_col` text NULL,
	`visible_col` smallint NULL,
	`sort_col` integer NULL,
	`icon_col` text NULL,
	`redirect_col` text NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`del_flag` smallint NULL,
	`tenant_id` text NULL,
	`is_tenant_col` smallint NULL,
	`title_col` text NULL,
	CONSTRAINT `flyflow_menu_template_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_menu_template` COMMENT '菜单管理--模板';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `parent_id_col` COMMENT '父菜单ID';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `name_col` COMMENT '菜单唯一标识';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `type_col` COMMENT '菜单类型(1:菜单；2:目录；3:外链；4:按钮)';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `path_col` COMMENT '路由路径(浏览器地址栏路径)';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `component_col` COMMENT '组件路径(vue页面完整路径，省略.vue后缀)';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `perm_col` COMMENT '权限标识';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `unique_id_col` COMMENT '唯一id';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `visible_col` COMMENT '显示状态(1-显示;0-隐藏)';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `sort_col` COMMENT '排序';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `icon_col` COMMENT '菜单图标';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `redirect_col` COMMENT '跳转路径';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `is_tenant_col` COMMENT '是否运行分发给租户';
ALTER TABLE `flyflow`.`flyflow_menu_template` MODIFY `title_col` COMMENT '菜单名称';


-- `flyflow`.`flyflow_message` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_message`;

CREATE TABLE `flyflow`.`flyflow_message` (
                                             `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`type_col` text NULL,
	`readed_col` smallint NULL,
	`user_id_col` text NULL,
	`biz_unique_id_col` text NULL,
	`param_col` text NULL,
	`content_col` text NULL,
	`title_col` text NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`tenant_id` text NULL,
	`process_tenant_id_col` text NULL,
	CONSTRAINT `flyflow_message_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_message` COMMENT '通知消息';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_message` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `type_col` COMMENT '类型';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `readed_col` COMMENT '是否已读';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `user_id_col` COMMENT '用户id';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `biz_unique_id_col` COMMENT '业务唯一id';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `param_col` COMMENT '消息参数';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `content_col` COMMENT '消息内容';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `title_col` COMMENT '消息头';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_message` MODIFY `process_tenant_id_col` COMMENT '流程所属租户id';


-- `flyflow`.`flyflow_message_template` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_message_template`;

CREATE TABLE `flyflow`.`flyflow_message_template` (
                                                      `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`title_col` text NULL,
	`content_col` text NULL,
	`tenant_id` text NULL,
	`type_col` text NULL,
	CONSTRAINT `flyflow_message_template_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_message_template` COMMENT '消息模板';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_message_template` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_message_template` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_message_template` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_message_template` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_message_template` MODIFY `title_col` COMMENT '标题';
ALTER TABLE `flyflow`.`flyflow_message_template` MODIFY `content_col` COMMENT '内容';
ALTER TABLE `flyflow`.`flyflow_message_template` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_message_template` MODIFY `type_col` COMMENT '类型';


-- `flyflow`.`flyflow_message_template_variable` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_message_template_variable`;

CREATE TABLE `flyflow`.`flyflow_message_template_variable` (
                                                               `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`key_col` text NULL,
	`tenant_id` text NULL,
	`type_col` text NULL,
	CONSTRAINT `flyflow_message_template_variable_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_message_template_variable` COMMENT '消息模板-变量';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_message_template_variable` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_message_template_variable` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_message_template_variable` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_message_template_variable` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_message_template_variable` MODIFY `name_col` COMMENT '变量名称';
ALTER TABLE `flyflow`.`flyflow_message_template_variable` MODIFY `key_col` COMMENT '变量key';
ALTER TABLE `flyflow`.`flyflow_message_template_variable` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_message_template_variable` MODIFY `type_col` COMMENT '类型';


-- `flyflow`.`flyflow_param_data` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_param_data`;

CREATE TABLE `flyflow`.`flyflow_param_data` (
                                                `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`param_group_key_col` text NULL,
	`data_col` text NULL,
	`param_key_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_param_data_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_param_data` COMMENT '流程节点数据';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_param_data` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_param_data` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_param_data` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_param_data` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_param_data` MODIFY `param_group_key_col` COMMENT '参数组key';
ALTER TABLE `flyflow`.`flyflow_param_data` MODIFY `data_col` COMMENT '数据';
ALTER TABLE `flyflow`.`flyflow_param_data` MODIFY `param_key_col` COMMENT '参数key';
ALTER TABLE `flyflow`.`flyflow_param_data` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_people_relation_biz` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_people_relation_biz`;

CREATE TABLE `flyflow`.`flyflow_people_relation_biz` (
                                                         `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`remark_col` text NULL,
	`code_col` text NULL,
	`status_col` integer NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_people_relation_biz_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_people_relation_biz` COMMENT '业务人员关联业务表';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_people_relation_biz` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_people_relation_biz` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_people_relation_biz` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_people_relation_biz` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_people_relation_biz` MODIFY `name_col` COMMENT '名字';
ALTER TABLE `flyflow`.`flyflow_people_relation_biz` MODIFY `remark_col` COMMENT '备注';
ALTER TABLE `flyflow`.`flyflow_people_relation_biz` MODIFY `status_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_people_relation_biz` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_people_relation_detail` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_people_relation_detail`;

CREATE TABLE `flyflow`.`flyflow_people_relation_detail` (
                                                            `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`type_id_col` text NULL,
	`contain_children_dept_col` smallint NULL,
	`type_col` text NULL,
	`biz_type_col` text NULL,
	`main_code_col` text NULL,
	`tenant_id` text NULL,
	`biz_code_col` text NULL,
	CONSTRAINT `flyflow_people_relation_detail_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` COMMENT '业务人员关联具体明细';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `type_id_col` COMMENT '用户id或者部门id';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `contain_children_dept_col` COMMENT '是否包含下级部门';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `type_col` COMMENT ' 类型 user dept';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `biz_type_col` COMMENT '业务类型 参与人 join 经办人 handle';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `main_code_col` COMMENT '业务关联编码';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_people_relation_detail` MODIFY `biz_code_col` COMMENT '业务编码';


-- `flyflow`.`flyflow_people_relation_main` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_people_relation_main`;

CREATE TABLE `flyflow`.`flyflow_people_relation_main` (
                                                          `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`handle_title_col` text NULL,
	`code_col` text NULL,
	`biz_code_col` text NULL,
	`tenant_id` text NULL,
	`join_title_col` text NULL,
	CONSTRAINT `flyflow_people_relation_main_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_people_relation_main` COMMENT '业务人员关联--人员主表';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_people_relation_main` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_people_relation_main` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_people_relation_main` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_people_relation_main` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_people_relation_main` MODIFY `handle_title_col` COMMENT '经办标题';
ALTER TABLE `flyflow`.`flyflow_people_relation_main` MODIFY `biz_code_col` COMMENT '业务编码';
ALTER TABLE `flyflow`.`flyflow_people_relation_main` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_people_relation_main` MODIFY `join_title_col` COMMENT '参与标题';


-- `flyflow`.`flyflow_personal_cert` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_personal_cert`;

CREATE TABLE `flyflow`.`flyflow_personal_cert` (
                                                   `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NOT NULL,
	`update_time` timestamp NULL,
	`user_id_col` text NULL,
	`tenant_id` text NULL,
	`cert_subject_col` text NULL,
	`cert_password_col` text NULL,
	`unique_code_col` text NULL,
	`cert_sn_col` text NULL,
	`pfx_col` text NULL,
	`effect_start_time_col` timestamp NULL,
	`effect_end_time_col` timestamp NULL,
	CONSTRAINT `flyflow_personal_cert_pkey` PRIMARY KEY (id, create_time)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_personal_cert` COMMENT '个人签章证书';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `user_id_col` COMMENT '用户id';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `cert_subject_col` COMMENT '证书主题';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `cert_password_col` COMMENT '证书密码';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `unique_code_col` COMMENT '证书唯一编码';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `cert_sn_col` COMMENT '证书序列化';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `pfx_col` COMMENT '文件内容';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `effect_start_time_col` COMMENT '证书生效开始日期';
ALTER TABLE `flyflow`.`flyflow_personal_cert` MODIFY `effect_end_time_col` COMMENT '证书生效结束日期';


-- `flyflow`.`flyflow_post` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_post`;

CREATE TABLE `flyflow`.`flyflow_post` (
                                          `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`key_col` text NULL,
	`status_col` integer NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_post_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_post` COMMENT '岗位';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_post` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_post` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_post` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_post` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_post` MODIFY `name_col` COMMENT '名字';
ALTER TABLE `flyflow`.`flyflow_post` MODIFY `status_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_post` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_process` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process`;

CREATE TABLE `flyflow`.`flyflow_process` (
                                             `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`name_col` text NULL,
	`logo_col` text NULL,
	`settings_col` text NULL,
	`group_id_col` text NULL,
	`form_items_col` text NULL,
	`content_col` text NULL,
	`remark_col` text NULL,
	`sort_col` integer NULL,
	`is_hidden_col` smallint NULL,
	`is_stop_col` smallint NULL,
	`admin_id_col` text NULL,
	`unique_id_col` text NULL,
	`admin_col` text NULL,
	`range_show_col` text NULL,
	`version_col` integer NULL,
	`tenant_id` text NULL,
	`form_items_pc_col` text NULL,
	CONSTRAINT `flyflow_process_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `flow_id_col` COMMENT '流程ID，关联Flowable的';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `name_col` COMMENT '流程名称';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `logo_col` COMMENT '图标配置';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `settings_col` COMMENT '设置项';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `group_id_col` COMMENT '分组ID';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `form_items_col` COMMENT '表单设置内容';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `content_col` COMMENT '流程设置内容';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `remark_col` COMMENT '备注';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `is_hidden_col` COMMENT '0 正常 1=隐藏';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `is_stop_col` COMMENT '0 正常 1=停用 ';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `admin_id_col` COMMENT '流程管理员';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `unique_id_col` COMMENT '唯一性id';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `admin_col` COMMENT '管理员';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `range_show_col` COMMENT '范围描述显示';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `version_col` COMMENT '版本';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process` MODIFY `form_items_pc_col` COMMENT '表单设置内容pc';


-- `flyflow`.`flyflow_process_form` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_form`;

CREATE TABLE `flyflow`.`flyflow_process_form` (
                                                  `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`unique_id_col` text NULL,
	`form_name_col` text NULL,
	`form_id_col` text NULL,
	`form_type_col` text NULL,
	`tenant_id` text NULL,
	`flow_id_col` text NULL,
	`content_col` text NULL,
	`sort_index` integer NULL,
	CONSTRAINT `flyflow_process_form_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_form` COMMENT '流程表单';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `unique_id_col` COMMENT '流程唯一id';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `form_name_col` COMMENT '表单名称';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `form_id_col` COMMENT '表单id';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `form_type_col` COMMENT '表单类型';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `content_col` COMMENT '表单属性';
ALTER TABLE `flyflow`.`flyflow_process_form` MODIFY `sort_index` COMMENT '排序';


-- `flyflow`.`flyflow_process_group` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_group`;

CREATE TABLE `flyflow`.`flyflow_process_group` (
                                                   `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`group_name_col` text NULL,
	`sort_col` integer NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_process_group_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_group` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_group` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_group` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_group` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_group` MODIFY `group_name_col` COMMENT '分组名';
ALTER TABLE `flyflow`.`flyflow_process_group` MODIFY `sort_col` COMMENT '排序';
ALTER TABLE `flyflow`.`flyflow_process_group` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_process_instance_assign_user_exception_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record`;

CREATE TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` (
                                                                                   `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`node_id_col` text NULL,
	`node_unique_id_col` text NULL,
	`main_node_id_col` text NULL,
	`main_node_unique_id_col` text NULL,
	`user_id_col` text NULL,
	`task_id_col` text NULL,
	`tenant_id` text NULL,
	`process_tenant_id_col` text NULL,
	`type_col` integer NULL,
	`content_col` text NULL,
	`target_user_id_col` text NULL,
	`biz_type_col` integer NULL,
	CONSTRAINT `flyflow_process_instance_assign_user_exception_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` COMMENT '执行人异常记录';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `node_id_col` COMMENT '节点id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `node_unique_id_col` COMMENT '节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `main_node_id_col` COMMENT '业务主节点id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `main_node_unique_id_col` COMMENT '业务主节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `user_id_col` COMMENT ' 用户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `task_id_col` COMMENT ' 任务id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `process_tenant_id_col` COMMENT '流程所属租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `type_col` COMMENT '类型';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `content_col` COMMENT '描述内容';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `target_user_id_col` COMMENT ' 目标关联用户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_exception_record` MODIFY `biz_type_col` COMMENT '业务类型';


-- `flyflow`.`flyflow_process_instance_assign_user_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_assign_user_record`;

CREATE TABLE `flyflow`.`flyflow_process_instance_assign_user_record` (
                                                                         `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`data_col` text NULL,
	`node_id_col` text NULL,
	`node_unique_id_col` text NULL,
	`main_node_id_col` text NULL,
	`main_node_unique_id_col` text NULL,
	`user_id_col` text NULL,
	`status_col` integer NULL,
	`start_time_col` timestamp NULL,
	`end_time_col` timestamp NULL,
	`task_id_col` text NULL,
	`approve_desc_col` text NULL,
	`node_name_col` text NULL,
	`task_type_col` text NULL,
	`local_data_col` text NULL,
	`tenant_id` text NULL,
	`process_tenant_id_col` text NULL,
	`auto_col` smallint NULL,
	`due_date_col` timestamp NULL,
	CONSTRAINT `flyflow_process_instance_assign_user_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` COMMENT '流程节点记录-执行人';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `data_col` COMMENT '表单数据';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `node_unique_id_col` COMMENT '节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `main_node_id_col` COMMENT '业务主节点id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `main_node_unique_id_col` COMMENT '业务主节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `user_id_col` COMMENT ' 用户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `status_col` COMMENT '节点状态';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `start_time_col` COMMENT '开始时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `end_time_col` COMMENT '结束时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `task_id_col` COMMENT ' 任务id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `approve_desc_col` COMMENT '审批意见';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `node_name_col` COMMENT ' 节点名称';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `task_type_col` COMMENT '任务类型';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `local_data_col` COMMENT '表单本地数据';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `process_tenant_id_col` COMMENT '流程所属租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `auto_col` COMMENT '是否是自动完成';
ALTER TABLE `flyflow`.`flyflow_process_instance_assign_user_record` MODIFY `due_date_col` COMMENT '任务过期时间';


-- `flyflow`.`flyflow_process_instance_comment` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_comment`;

CREATE TABLE `flyflow`.`flyflow_process_instance_comment` (
                                                              `id` character varying(50 char) NOT NULL,
	`parent_id_col` text NULL,
	`parent_user_id_col` text NULL,
	`user_id_col` text NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`content_col` text NULL,
	`image_list_col` text NULL,
	`file_list_col` text NULL,
	`tenant_id` text NULL,
	`parent_user_tenant_id_col` text NULL,
	`process_tenant_id_col` text NULL,
	CONSTRAINT `flyflow_process_instance_comment_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` COMMENT '流程评论';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `parent_id_col` COMMENT '回复的上级id';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `parent_user_id_col` COMMENT '回复的上级用户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `user_id_col` COMMENT '用户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `content_col` COMMENT '评论';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `image_list_col` COMMENT '图片列表';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `file_list_col` COMMENT '文件列表';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `parent_user_tenant_id_col` COMMENT '回复的上级租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_comment` MODIFY `process_tenant_id_col` COMMENT '流程所属租户id';


-- `flyflow`.`flyflow_process_instance_copy` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_copy`;

CREATE TABLE `flyflow`.`flyflow_process_instance_copy` (
                                                           `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`start_time_col` timestamp NULL,
	`node_time_col` timestamp NULL,
	`start_user_id_col` text NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`node_id_col` text NULL,
	`group_id_col` text NULL,
	`group_name_col` text NULL,
	`process_name_col` text NULL,
	`node_name_col` text NULL,
	`form_data_col` text NULL,
	`user_id_col` text NULL,
	`tenant_id` text NULL,
	`node_unique_id_col` text NULL,
	`main_node_id_col` text NULL,
	`main_node_unique_id_col` text NULL,
	CONSTRAINT `flyflow_process_instance_copy_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` COMMENT '流程抄送数据';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `start_time_col` COMMENT ' 流程发起时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `node_time_col` COMMENT '当前节点时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `start_user_id_col` COMMENT '发起人';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `process_instance_id_col` COMMENT '实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `node_id_col` COMMENT '节点id';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `group_id_col` COMMENT '分组id';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `group_name_col` COMMENT '分组名称';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `process_name_col` COMMENT '流程名称';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `node_name_col` COMMENT '节点 名称';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `form_data_col` COMMENT '表单数据';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `user_id_col` COMMENT '抄送人id';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `node_unique_id_col` COMMENT '节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `main_node_id_col` COMMENT '主节点id';
ALTER TABLE `flyflow`.`flyflow_process_instance_copy` MODIFY `main_node_unique_id_col` COMMENT '主节点唯一id';


-- `flyflow`.`flyflow_process_instance_form_value_change_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_form_value_change_record`;

CREATE TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` (
                                                                               `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`form_name_col` text NULL,
	`form_id_col` text NULL,
	`form_type_col` text NULL,
	`tenant_id` text NULL,
	`process_tenant_id_col` text NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`user_id_col` text NULL,
	`old_value_col` text NULL,
	`new_value_col` text NULL,
	CONSTRAINT `flyflow_process_instance_form_value_change_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` COMMENT '流程表单变化记录';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `form_name_col` COMMENT '表单名';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `form_id_col` COMMENT '表单id';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `form_type_col` COMMENT '表单类型';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `process_tenant_id_col` COMMENT '流程所属租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `process_instance_id_col` COMMENT '实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `user_id_col` COMMENT '抄送人id';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `old_value_col` COMMENT '旧值';
ALTER TABLE `flyflow`.`flyflow_process_instance_form_value_change_record` MODIFY `new_value_col` COMMENT '新值';


-- `flyflow`.`flyflow_process_instance_node_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_node_record`;

CREATE TABLE `flyflow`.`flyflow_process_instance_node_record` (
                                                                  `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`data_col` text NULL,
	`node_id_col` text NULL,
	`node_unique_id_col` text NULL,
	`main_node_id_col` text NULL,
	`start_end_main_node_type_col` integer NULL,
	`main_node_unique_id_col` text NULL,
	`approve_result_col` integer NULL,
	`node_type_col` text NULL,
	`node_name_col` text NULL,
	`status_col` integer NULL,
	`auto_jump_to_node_id_col` text NULL,
	`start_time_col` timestamp NULL,
	`end_time_col` timestamp NULL,
	`parent_node_id_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_process_instance_node_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` COMMENT '流程节点记录';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `data_col` COMMENT '表单数据';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `node_unique_id_col` COMMENT '节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `main_node_id_col` COMMENT '主节点id';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `start_end_main_node_type_col` COMMENT '开始结束节点类型  1 开始节点 2结束节点';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `main_node_unique_id_col` COMMENT '业务主节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `approve_result_col` COMMENT '审批结果 1通过2拒绝';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `node_type_col` COMMENT '节点类型';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `node_name_col` COMMENT '节点名字';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `status_col` COMMENT '节点状态0未开始1进行中2已结束3已撤销';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `auto_jump_to_node_id_col` COMMENT '要自动跳到的节点--现在只针对驳回后的审批通过';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `start_time_col` COMMENT '开始时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `end_time_col` COMMENT '结束时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `parent_node_id_col` COMMENT '上一层级id';
ALTER TABLE `flyflow`.`flyflow_process_instance_node_record` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_process_instance_oper_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_oper_record`;

CREATE TABLE `flyflow`.`flyflow_process_instance_oper_record` (
                                                                  `id` character varying(50 char) NOT NULL,
	`user_id_col` text NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`node_id_col` text NULL,
	`main_node_id_col` text NULL,
	`node_name_col` text NULL,
	`process_instance_id_col` text NULL,
	`comment_col` text NULL,
	`oper_type_col` text NULL,
	`oper_desc_col` text NULL,
	`image_list_col` text NULL,
	`file_list_col` text NULL,
	`sign_url_col` text NULL,
	`tenant_id` text NULL,
	`process_tenant_id_col` text NULL,
	`task_id_col` text NULL,
	`contract_url_col` text NULL,
	`title_col` text NULL,
	CONSTRAINT `flyflow_process_instance_oper_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` COMMENT '流程人员操作记录';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `user_id_col` COMMENT '用户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `node_id_col` COMMENT '节点id';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `main_node_id_col` COMMENT '业务主节点id';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `node_name_col` COMMENT '节点名称';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `comment_col` COMMENT '评论';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `oper_type_col` COMMENT '操作类型';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `oper_desc_col` COMMENT '操作描述';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `image_list_col` COMMENT '图片列表';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `file_list_col` COMMENT '文件列表';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `sign_url_col` COMMENT '签名的url';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `process_tenant_id_col` COMMENT '流程所属租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `task_id_col` COMMENT ' 任务id';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `contract_url_col` COMMENT '签署合同的url';
ALTER TABLE `flyflow`.`flyflow_process_instance_oper_record` MODIFY `title_col` COMMENT '标题';


-- `flyflow`.`flyflow_process_instance_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_record`;

CREATE TABLE `flyflow`.`flyflow_process_instance_record` (
                                                             `id` character varying(50 char) NOT NULL,
	`name_col` text NULL,
	`logo_col` text NULL,
	`user_id_col` text NULL,
	`main_dept_id_col` text NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`process_instance_biz_code_col` text NULL,
	`process_instance_biz_key_col` text NULL,
	`suspend_col` smallint NULL,
	`form_data_col` text NULL,
	`group_id_col` text NULL,
	`group_name_col` text NULL,
	`status_col` integer NULL,
	`end_time_col` timestamp NULL,
	`parent_process_instance_id_col` text NULL,
	`content_col` text NULL,
	`result_col` integer NULL,
	`tenant_id` text NULL,
	`parent_process_node_unique_id_col` text NULL,
	`parent_process_node_id_col` text NULL,
	CONSTRAINT `flyflow_process_instance_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_record` COMMENT '流程记录';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `name_col` COMMENT '流程名字';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `logo_col` COMMENT '头像';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `user_id_col` COMMENT '发起人的用户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `main_dept_id_col` COMMENT '发起人主部门id';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `process_instance_biz_code_col` COMMENT '流程实例业务编码';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `process_instance_biz_key_col` COMMENT '流程实例业务key';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `suspend_col` COMMENT '是否挂起了';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `form_data_col` COMMENT '表单数据';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `group_id_col` COMMENT '组id';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `group_name_col` COMMENT '组名称';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `status_col` COMMENT '状态1进行中2已结束3已撤销';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `end_time_col` COMMENT '结束时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `parent_process_instance_id_col` COMMENT '上级流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `content_col` COMMENT '流程实例流程图';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `result_col` COMMENT '结果1同意2拒绝3撤销';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `parent_process_node_unique_id_col` COMMENT '主流程的节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_record` MODIFY `parent_process_node_id_col` COMMENT '主流程的节点id';


-- `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record`;

CREATE TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` (
                                                                                     `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`node_id_col` text NULL,
	`node_unique_id_col` text NULL,
	`tenant_id` text NULL,
	`file_url_col` text NULL,
	`file_name_col` text NULL,
	CONSTRAINT `flyflow_process_instance_sign_contract_node_file_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` COMMENT '签署合同节点下的文件记录';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `node_unique_id_col` COMMENT '节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `file_url_col` COMMENT '签署之后的文件url';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_node_file_record` MODIFY `file_name_col` COMMENT '文件名称';


-- `flyflow`.`flyflow_process_instance_sign_contract_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_sign_contract_record`;

CREATE TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` (
                                                                           `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`node_id_col` text NULL,
	`node_unique_id_col` text NULL,
	`tenant_id` text NULL,
	`file_url_col` text NULL,
	`file_name_col` text NULL,
	`sign_start_time_col` timestamp NULL,
	`sign_end_time_col` timestamp NULL,
	CONSTRAINT `flyflow_process_instance_sign_contract_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` COMMENT '合同记录';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `node_unique_id_col` COMMENT '节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `file_url_col` COMMENT '签署之后的文件url';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `file_name_col` COMMENT '文件名称';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `sign_start_time_col` COMMENT '签署开始时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_record` MODIFY `sign_end_time_col` COMMENT '签署结束时间';


-- `flyflow`.`flyflow_process_instance_sign_contract_user_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record`;

CREATE TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` (
                                                                                `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`node_id_col` text NULL,
	`node_unique_id_col` text NULL,
	`user_id_col` text NULL,
	`task_id_col` text NULL,
	`tenant_id` text NULL,
	`sign_result_col` integer NULL,
	`seal_type_col` text NULL,
	`sign_url_col` text NULL,
	`config_col` text NULL,
	CONSTRAINT `flyflow_process_instance_sign_contract_user_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` COMMENT '用户签署合同记录';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `process_instance_id_col` COMMENT '流程实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `node_unique_id_col` COMMENT '节点唯一id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `user_id_col` COMMENT ' 用户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `task_id_col` COMMENT ' 任务id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `sign_result_col` COMMENT '签署结果  1未签署2已签署3拒签4签署中';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `seal_type_col` COMMENT '签章类型';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `sign_url_col` COMMENT '签署之后的文件url';
ALTER TABLE `flyflow`.`flyflow_process_instance_sign_contract_user_record` MODIFY `config_col` COMMENT '签署配置';


-- `flyflow`.`flyflow_process_instance_user_copy` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_instance_user_copy`;

CREATE TABLE `flyflow`.`flyflow_process_instance_user_copy` (
                                                                `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`start_user_id_col` text NULL,
	`flow_id_col` text NULL,
	`process_instance_id_col` text NULL,
	`group_id_col` text NULL,
	`group_name_col` text NULL,
	`process_name_col` text NULL,
	`user_id_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_process_instance_user_copy_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` COMMENT '流程抄送数据--用户和实例唯一值';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `start_user_id_col` COMMENT '发起人';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `process_instance_id_col` COMMENT '实例id';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `group_id_col` COMMENT '分组id';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `group_name_col` COMMENT '分组名称';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `process_name_col` COMMENT '流程名称';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `user_id_col` COMMENT '抄送人id';
ALTER TABLE `flyflow`.`flyflow_process_instance_user_copy` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_process_main` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_main`;

CREATE TABLE `flyflow`.`flyflow_process_main` (
                                                  `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`logo_col` text NULL,
	`group_id_col` text NULL,
	`sort_col` integer NULL,
	`unique_id_col` text NULL,
	`range_show_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_process_main_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_main` COMMENT '流程主表';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `name_col` COMMENT '表单名称';
ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `logo_col` COMMENT '图标配置';
ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `group_id_col` COMMENT '分组ID';
ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `unique_id_col` COMMENT '唯一性id';
ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `range_show_col` COMMENT '范围描述显示';
ALTER TABLE `flyflow`.`flyflow_process_main` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_process_starter` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_starter`;

CREATE TABLE `flyflow`.`flyflow_process_starter` (
                                                     `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`type_id_col` text NULL,
	`contain_children_dept_col` smallint NULL,
	`type_col` text NULL,
	`process_id_col` text NULL,
	`data_col` text NULL,
	`tenant_id` text NULL,
	`flow_id_col` text NULL,
	CONSTRAINT `flyflow_process_starter_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_starter` COMMENT '流程发起人范围';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `type_id_col` COMMENT '用户id或者部门id';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `contain_children_dept_col` COMMENT '是否包含下级部门';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `type_col` COMMENT ' 类型 user dept';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `process_id_col` COMMENT '流程表id';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `data_col` COMMENT '数据';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_process_starter` MODIFY `flow_id_col` COMMENT '流程id';


-- `flyflow`.`flyflow_process_sub_process` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_process_sub_process`;

CREATE TABLE `flyflow`.`flyflow_process_sub_process` (
                                                         `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`flow_id_col` text NULL,
	`sub_flow_id_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_process_sub_process_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_process_sub_process` COMMENT '流程关联下的子流程';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_process_sub_process` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_process_sub_process` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_process_sub_process` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_process_sub_process` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_process_sub_process` MODIFY `flow_id_col` COMMENT '流程id';
ALTER TABLE `flyflow`.`flyflow_process_sub_process` MODIFY `sub_flow_id_col` COMMENT '子流程id';
ALTER TABLE `flyflow`.`flyflow_process_sub_process` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_role` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_role`;

CREATE TABLE `flyflow`.`flyflow_role` (
                                          `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NOT NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`key_col` text NULL,
	`status_col` integer NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_role_pkey` PRIMARY KEY (id, create_time)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_role` COMMENT '角色';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_role` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_role` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_role` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_role` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_role` MODIFY `name_col` COMMENT '角色名字';
ALTER TABLE `flyflow`.`flyflow_role` MODIFY `status_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_role` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_role_menu` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_role_menu`;

CREATE TABLE `flyflow`.`flyflow_role_menu` (
                                               `id` character varying(50 char) NOT NULL,
	`role_id_col` text NULL,
	`menu_id_col` text NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_role_menu_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_role_menu` COMMENT '角色和菜单关联表';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_role_menu` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_role_menu` MODIFY `role_id_col` COMMENT '角色ID';
ALTER TABLE `flyflow`.`flyflow_role_menu` MODIFY `menu_id_col` COMMENT '菜单ID';
ALTER TABLE `flyflow`.`flyflow_role_menu` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_role_menu` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_role_menu` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_role_menu` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_signature_record` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_signature_record`;

CREATE TABLE `flyflow`.`flyflow_signature_record` (
                                                      `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`url_col` text NULL,
	`user_id_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_signature_record_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_signature_record` COMMENT '签名记录';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_signature_record` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_signature_record` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_signature_record` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_signature_record` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_signature_record` MODIFY `url_col` COMMENT '图片地址';
ALTER TABLE `flyflow`.`flyflow_signature_record` MODIFY `user_id_col` COMMENT '用户id';
ALTER TABLE `flyflow`.`flyflow_signature_record` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_tenant` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_tenant`;

CREATE TABLE `flyflow`.`flyflow_tenant` (
                                            `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`name_col` text NULL,
	`admin_id_col` text NULL,
	`status_col` integer NULL,
	`tenant_id` text NULL,
	`admin_phone_col` text NULL,
	`admin_name_col` text NULL,
	`default_external_task_recipient_id_col` text NULL,
	`default_external_task_recipient_content_col` text NULL,
	CONSTRAINT `flyflow_tenant_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_tenant` COMMENT '租户表';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `name_col` COMMENT '名字';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `admin_id_col` COMMENT '管理员id';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `status_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `admin_phone_col` COMMENT '管理员手机号';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `admin_name_col` COMMENT '管理员姓名';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `default_external_task_recipient_id_col` COMMENT '默认的外部任务对接人id';
ALTER TABLE `flyflow`.`flyflow_tenant` MODIFY `default_external_task_recipient_content_col` COMMENT '默认的外部任务对接人信息  包括id和姓名';


-- `flyflow`.`flyflow_user` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_user`;

CREATE TABLE `flyflow`.`flyflow_user` (
                                          `id` character varying(50 char) NOT NULL,
	`name_col` text NULL,
	`pinyin_col` text NULL,
	`py_col` text NULL,
	`avatar_url_col` text NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NOT NULL,
	`password_key_col` text NULL,
	`update_time` timestamp NULL,
	`password_col` text NULL,
	`email_col` text NULL,
	`phone_col` text NULL,
	`status_col` integer NULL,
	`parent_id_col` text NULL,
	`tenant_id` text NULL,
	`is_fs_account_col` smallint NULL,
	`is_dd_account_col` smallint NULL,
	`is_qw_account_col` smallint NULL,
	CONSTRAINT `flyflow_user_pkey` PRIMARY KEY (id, create_time)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_user` COMMENT '用户表';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_user` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `name_col` COMMENT '用户名';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `pinyin_col` COMMENT '拼音  全拼';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `py_col` COMMENT '拼音, 首字母缩写';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `avatar_url_col` COMMENT '头像url';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `password_key_col` COMMENT '登录密码校验key';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `password_col` COMMENT '登录密码';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `email_col` COMMENT '电子邮箱';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `phone_col` COMMENT '手机号';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `status_col` COMMENT '1启用0禁用';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `parent_id_col` COMMENT '直属领导id';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `is_fs_account_col` COMMENT '是否是飞书账号，只有飞书账号才会给飞书发消息';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `is_dd_account_col` COMMENT '是否是钉钉账号';
ALTER TABLE `flyflow`.`flyflow_user` MODIFY `is_qw_account_col` COMMENT '是否是企微账号';


-- `flyflow`.`flyflow_user_field` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_user_field`;

CREATE TABLE `flyflow`.`flyflow_user_field` (
                                                `id` character varying(50 char) NOT NULL,
	`name_col` text NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`type_col` text NULL,
	`required_col` smallint NULL,
	`props_col` text NULL,
	`key_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_user_field_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_user_field` COMMENT '用户字段';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `name_col` COMMENT '用户名';
ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `type_col` COMMENT '字段类型';
ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `required_col` COMMENT '是否必填';
ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `props_col` COMMENT '配置json字符串';
ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `key_col` COMMENT '字段';
ALTER TABLE `flyflow`.`flyflow_user_field` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_user_field_data` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_user_field_data`;

CREATE TABLE `flyflow`.`flyflow_user_field_data` (
                                                     `id` character varying(50 char) NOT NULL,
	`user_id_col` text NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`data_col` text NULL,
	`key_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_user_field_data_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_user_field_data` COMMENT '用户字段-数据';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_user_field_data` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_user_field_data` MODIFY `user_id_col` COMMENT '用户id';
ALTER TABLE `flyflow`.`flyflow_user_field_data` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_user_field_data` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_user_field_data` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_user_field_data` MODIFY `data_col` COMMENT '数据';
ALTER TABLE `flyflow`.`flyflow_user_field_data` MODIFY `key_col` COMMENT '字段';
ALTER TABLE `flyflow`.`flyflow_user_field_data` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_user_label` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_user_label`;

CREATE TABLE `flyflow`.`flyflow_user_label` (
                                                `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`user_id_col` text NULL,
	`label_key_col` text NULL,
	`tenant_id` text NULL,
	`label_group_key_col` text NULL,
	`query_label_key_col` text NULL,
	CONSTRAINT `flyflow_user_label_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_user_label` COMMENT '用户-标签';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_user_label` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_user_label` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_user_label` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_user_label` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_user_label` MODIFY `user_id_col` COMMENT '用户id';
ALTER TABLE `flyflow`.`flyflow_user_label` MODIFY `label_key_col` COMMENT '标签key';
ALTER TABLE `flyflow`.`flyflow_user_label` MODIFY `tenant_id` COMMENT '租户id';
ALTER TABLE `flyflow`.`flyflow_user_label` MODIFY `label_group_key_col` COMMENT '标签组key';
ALTER TABLE `flyflow`.`flyflow_user_label` MODIFY `query_label_key_col` COMMENT '标签查询key';


-- `flyflow`.`flyflow_user_post` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_user_post`;

CREATE TABLE `flyflow`.`flyflow_user_post` (
                                               `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`user_id_col` text NULL,
	`post_id_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_user_post_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_user_post` COMMENT '用户-岗位';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_user_post` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_user_post` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_user_post` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_user_post` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_user_post` MODIFY `user_id_col` COMMENT '用户id';
ALTER TABLE `flyflow`.`flyflow_user_post` MODIFY `post_id_col` COMMENT '岗位id';
ALTER TABLE `flyflow`.`flyflow_user_post` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_user_role` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_user_role`;

CREATE TABLE `flyflow`.`flyflow_user_role` (
                                               `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`user_id_col` text NULL,
	`role_id_col` text NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_user_role_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_user_role` COMMENT '用户-角色';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_user_role` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_user_role` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_user_role` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_user_role` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_user_role` MODIFY `user_id_col` COMMENT '用户id';
ALTER TABLE `flyflow`.`flyflow_user_role` MODIFY `role_id_col` COMMENT '角色id';
ALTER TABLE `flyflow`.`flyflow_user_role` MODIFY `tenant_id` COMMENT '租户id';


-- `flyflow`.`flyflow_work_date` definition

-- Drop table

-- DROP TABLE `flyflow`.`flyflow_work_date`;

CREATE TABLE `flyflow`.`flyflow_work_date` (
                                               `id` character varying(50 char) NOT NULL,
	`del_flag` smallint NULL,
	`create_time` timestamp NULL,
	`update_time` timestamp NULL,
	`date_col` date NULL,
	`type_col` integer NULL,
	`tenant_id` text NULL,
	CONSTRAINT `flyflow_work_date_pkey` PRIMARY KEY (id)
)TABLESPACE sys_default;
ALTER TABLE `flyflow`.`flyflow_work_date` COMMENT '工作日配置';

-- Column comments

ALTER TABLE `flyflow`.`flyflow_work_date` MODIFY `id` COMMENT 'id';
ALTER TABLE `flyflow`.`flyflow_work_date` MODIFY `del_flag` COMMENT '逻辑删除字段';
ALTER TABLE `flyflow`.`flyflow_work_date` MODIFY `create_time` COMMENT '创建时间';
ALTER TABLE `flyflow`.`flyflow_work_date` MODIFY `update_time` COMMENT '更新时间';
ALTER TABLE `flyflow`.`flyflow_work_date` MODIFY `date_col` COMMENT '日期';
ALTER TABLE `flyflow`.`flyflow_work_date` MODIFY `type_col` COMMENT '类型 1工作日 2休息日';
ALTER TABLE `flyflow`.`flyflow_work_date` MODIFY `tenant_id` COMMENT '租户id';


INSERT INTO `flyflow`.`ACT_GE_PROPERTY` (`NAME_`,`VALUE_`,`REV_`) VALUES
                                                                      ('batch.schema.version','7.0.0.0',1),
                                                                      ('cfg.execution-related-entities-count','true',1),
                                                                      ('cfg.task-related-entities-count','true',1),
                                                                      ('common.schema.version','7.0.0.0',1),
                                                                      ('entitylink.schema.version','7.0.0.0',1),
                                                                      ('eventsubscription.schema.version','7.0.0.0',1),
                                                                      ('identitylink.schema.version','7.0.0.0',1),
                                                                      ('job.schema.version','7.0.0.0',1),
                                                                      ('next.dbid','1',1),
                                                                      ('schema.history','create(7.0.0.0)',1);
INSERT INTO `flyflow`.`ACT_GE_PROPERTY` (`NAME_`,`VALUE_`,`REV_`) VALUES
                                                                      ('schema.version','7.0.0.0',1),
                                                                      ('task.schema.version','7.0.0.0',1),
                                                                      ('variable.schema.version','7.0.0.0',1);INSERT INTO `flyflow`.`FLW_EV_DATABASECHANGELOG` (`ID`,`AUTHOR`,`FILENAME`,`DATEEXECUTED`,`ORDEREXECUTED`,`EXECTYPE`,`MD5SUM`,`DESCRIPTION`,`COMMENTS`,`TAG`,`LIQUIBASE`,`CONTEXTS`,`LABELS`,`DEPLOYMENT_ID`) VALUES
                                                                                                                                                                                                                                                                                                                                ('1','flowable','org/flowable/eventregistry/db/liquibase/flowable-eventregistry-db-changelog.xml','2025-06-03 10:38:45',1,'EXECUTED','9:63268f536c469325acef35970312551b','createTable tableName=FLW_EVENT_DEPLOYMENT; createTable tableName=FLW_EVENT_RESOURCE; createTable tableName=FLW_EVENT_DEFINITION; createIndex indexName=ACT_IDX_EVENT_DEF_UNIQ, tableName=FLW_EVENT_DEFINITION; createTable tableName=FLW_CHANNEL_DEFIN...',NULL,NULL,'4.29.2',NULL,NULL,'8918321000'),
                                                                                                                                                                                                                                                                                                                                ('2','flowable','org/flowable/eventregistry/db/liquibase/flowable-eventregistry-db-changelog.xml','2025-06-03 10:38:47',2,'EXECUTED','9:dcb58b7dfd6dbda66939123a96985536','addColumn tableName=FLW_CHANNEL_DEFINITION; addColumn tableName=FLW_CHANNEL_DEFINITION',NULL,NULL,'4.29.2',NULL,NULL,'8918321000'),
                                                                                                                                                                                                                                                                                                                                ('3','flowable','org/flowable/eventregistry/db/liquibase/flowable-eventregistry-db-changelog.xml','2025-06-03 10:38:48',3,'EXECUTED','9:d0c05678d57af23ad93699991e3bf4f6','customChange',NULL,NULL,'4.29.2',NULL,NULL,'8918321000');INSERT INTO `flyflow`.`FLW_EV_DATABASECHANGELOGLOCK` (`ID`,`LOCKED`,`LOCKGRANTED`,`LOCKEDBY`) VALUES
    (1,0,NULL,NULL);INSERT INTO `flyflow`.`flyflow_dept` (`id`,`name_col`,`parent_id_col`,`del_flag`,`create_time`,`update_time`,`status_col`,`sort_col`,`tenant_id`) VALUES
                                                                                                                                                                          ('1','FlyFlow','0',0,'2023-05-05 15:22:42','2024-06-01 03:31:28',1,1,'1'),
                                                                                                                                                                          ('2','研发部','1',0,'2023-05-05 15:30:10','2024-06-01 03:31:28',1,1,'1'),
                                                                                                                                                                          ('3','市场部','1',0,'2023-05-05 22:26:07','2024-06-01 03:31:28',1,2,'1'),
                                                                                                                                                                          ('4','财务部','1',0,'2023-05-05 23:07:20','2024-06-01 03:31:28',1,1,'1'),
                                                                                                                                                                          ('5','销售部','1',0,'2023-07-07 00:01:54','2024-06-01 03:31:28',1,3,'1'),
                                                                                                                                                                          ('6','售后部','1',0,'2024-12-13 21:34:57','2024-12-13 21:34:59',1,1,'1'),
                                                                                                                                                                          ('7','人力资源部','1',0,'2024-12-13 21:34:57','2024-12-13 21:34:59',1,1,'1'),
                                                                                                                                                                          ('8','采购部','1',0,'2024-12-13 21:34:57','2024-12-13 21:34:59',1,1,'1'),
                                                                                                                                                                          ('9','生产部','1',0,'2024-12-13 21:34:57','2024-12-13 21:34:59',1,1,'1');INSERT INTO `flyflow`.`flyflow_dept_user` (`id`,`dept_id_col`,`del_flag`,`user_id_col`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                       ('225179800140488704','5',0,'225179799905607680','2024-12-13 22:05:08','2024-12-13 22:05:08','1'),
                                                                                                                                                                                                                                                                                                                                                                                       ('225179800392146944','9',0,'225179800341815296','2024-12-13 22:05:08','2024-12-13 22:05:08','1'),
                                                                                                                                                                                                                                                                                                                                                                                       ('225179800647999488','4',0,'225179800597667840','2024-12-13 22:05:08','2024-12-13 22:05:08','1'),
                                                                                                                                                                                                                                                                                                                                                                                       ('225179800903852032','3',0,'225179800845131776','2024-12-13 22:05:08','2024-12-13 22:05:08','1'),
                                                                                                                                                                                                                                                                                                                                                                                       ('225179801147121664','4',0,'225179801092595712','2024-12-13 22:05:08','2024-12-13 22:05:08','1'),
                                                                                                                                                                                                                                                                                                                                                                                       ('225179801407168512','7',0,'225179801344253952','2024-12-13 22:05:08','2024-12-13 22:05:08','1'),
                                                                                                                                                                                                                                                                                                                                                                                       ('225179801654632448','9',0,'225179801604300800','2024-12-13 22:05:08','2024-12-13 22:05:08','1'),
                                                                                                                                                                                                                                                                                                                                                                                       ('225179801918873600','5',0,'225179801864347648','2024-12-13 22:05:08','2024-12-13 22:05:08','1'),
                                                                                                                                                                                                                                                                                                                                                                                       ('225179802204086272','9',0,'225179802136977408','2024-12-13 22:05:08','2024-12-13 22:05:08','1'),
                                                                                                                                                                                                                                                                                                                                                                                       ('225179802480910336','8',0,'225179802422190080','2024-12-13 22:05:09','2024-12-13 22:05:09','1');
INSERT INTO `flyflow`.`flyflow_dept_user` (`id`,`dept_id_col`,`del_flag`,`user_id_col`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('225179802732568576','7',0,'225179802673848320','2024-12-13 22:05:09','2024-12-13 22:05:09','1'),
                                                                                                                                    ('225179802975838208','1',0,'225179802921312256','2024-12-13 22:05:09','2024-12-13 22:05:09','1'),
                                                                                                                                    ('225179803223302144','4',0,'225179803164581888','2024-12-13 22:05:09','2024-12-13 22:05:09','1'),
                                                                                                                                    ('225179803479154688','1',0,'225179803428823040','2024-12-13 22:05:09','2024-12-13 22:05:09','1'),
                                                                                                                                    ('225179803735007232','6',0,'225179803680481280','2024-12-13 22:05:09','2024-12-13 22:05:09','1'),
                                                                                                                                    ('225179803969888256','6',0,'225179803919556608','2024-12-13 22:05:09','2024-12-13 22:05:09','1'),
                                                                                                                                    ('225179804200574976','8',0,'225179804154437632','2024-12-13 22:05:09','2024-12-13 22:05:09','1'),
                                                                                                                                    ('225179804448038912','6',0,'225179804393512960','2024-12-13 22:05:09','2024-12-13 22:05:09','1'),
                                                                                                                                    ('225179804687114240','3',0,'225179804636782592','2024-12-13 22:05:09','2024-12-13 22:05:09','1'),
                                                                                                                                    ('225180619975852032','3',0,'225180619703222272','2024-12-13 22:08:23','2024-12-13 22:08:23','1');
INSERT INTO `flyflow`.`flyflow_dept_user` (`id`,`dept_id_col`,`del_flag`,`user_id_col`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('225180620231704576','4',0,'225180620181372928','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180620483362816','8',0,'225180620428836864','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180620735021056','8',0,'225180620680495104','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180620995067904','2',0,'225180620940541952','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180621255114752','4',0,'225180621200588800','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180621506772992','5',0,'225180621456441344','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180621754236928','3',0,'225180621703905280','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180622014283776','6',0,'225180621955563520','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180622291107840','7',0,'225180622228193280','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180622551154688','8',0,'225180622500823040','2024-12-13 22:08:24','2024-12-13 22:08:24','1');
INSERT INTO `flyflow`.`flyflow_dept_user` (`id`,`dept_id_col`,`del_flag`,`user_id_col`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('225180622786035712','8',0,'225180622735704064','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180623033499648','2',0,'225180622970585088','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180623301935104','8',0,'225180623243214848','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180623536816128','5',0,'225180623486484480','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180623767502848','5',0,'225180623717171200','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180624006578176','6',0,'225180623952052224','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180624270819328','5',0,'225180624220487680','2024-12-13 22:08:24','2024-12-13 22:08:24','1'),
                                                                                                                                    ('225180624514088960','2',0,'225180624463757312','2024-12-13 22:08:25','2024-12-13 22:08:25','1');INSERT INTO `flyflow`.`flyflow_dict` (`id`,`del_flag`,`create_time`,`update_time`,`name_col`,`remark_col`,`status_col`,`tenant_id`,`type_code_col`,`value_col`,`sort_col`,`parent_value_col`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                                                                        ('326980430541217792',0,'2025-09-20 20:04:30','2025-09-20 20:04:30','公章',NULL,1,'1','SealType','gz',1,NULL),
                                                                                                                                                                                                                                                                                                                                                                                                                                        ('326980430541217793',0,'2025-09-20 20:04:30','2025-09-20 20:04:30','公章',NULL,1,'default','SealType','gz',1,NULL);INSERT INTO `flyflow`.`flyflow_dict_type` (`id`,`del_flag`,`create_time`,`update_time`,`name_col`,`remark_col`,`code_col`,`status_col`,`tenant_id`,`data_type_col`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('326980349133971456',0,'2025-09-20 20:04:10','2025-09-20 20:04:10','印章类型','系统默认','SealType',1,'1','list'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('326980349133971457',0,'2025-09-20 20:04:10','2025-09-20 20:04:10','印章类型','系统默认','SealType',1,'default','list');INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('1','0','/system',2,'/system','Layout',NULL,'4b2bc89a23f34e5585e3eb539294226c',1,1,'flyflow:system','/system/user','2021-08-28 09:12:21','2025-01-07 22:19:26',0,NULL,1,'系统管理'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('100','1','UserField',1,'/system/prop','system/userfield/index',NULL,'3eb3be77371b4472bd6dfaad2a48ab94',1,1,'flyflow:file-staff',NULL,'2023-07-17 22:16:44','2025-01-07 22:48:00',0,NULL,1,'自定义用户字段'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('101','1','Message',1,'/system/message','system/message/index',NULL,'70ece89aa2eb4417b798dd13ce776bb0',1,1,'flyflow:communication',NULL,'2023-07-25 20:37:35','2025-01-07 22:43:51',0,NULL,1,'消息列表'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('126d3ff9fa6fbd593eb5d42bfc7471e4','91',NULL,4,NULL,NULL,'flowmain:manage','f438d04126634917b84924eea27d533a',1,1,NULL,NULL,'2024-06-20 10:57:51','2024-06-20 10:57:51',0,NULL,1,'查看版本列表'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('1716270348700979202','1','Version',1,'/system/version','system/version/index',NULL,'3f61eb138f1f4c59a66ac2674c03ec1e',1,1,'flyflow:branch-two',NULL,'2023-10-23 09:48:33','2025-01-07 22:42:46',0,NULL,0,'前端版本维护'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('1722242469999517698','89','flowManage',1,'/flow/datamanage','flyflow/views/flow/datamanage',NULL,'502b4bc8119946ab9c04eb69044e987a',1,1,'flyflow:data-display',NULL,'2023-11-08 21:19:37','2025-01-07 22:27:32',0,NULL,1,'数据管理'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('1732310200470892545','3',NULL,4,NULL,NULL,'sys:role:perm','0c95fef0133d4547944a134b2ff78a9c',1,1,NULL,NULL,'2023-12-06 16:05:11','2024-06-01 11:30:44',0,NULL,1,'分配角色权限'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('1791032860534558721','1','Post',1,'/system/post','system/post/index',NULL,'8cf32124c97d4edba118717ec6579247',1,1,'flyflow:user-positioning',NULL,'2024-05-16 17:08:04','2025-01-07 22:41:44',0,NULL,1,'岗位管理'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('1791033054936354818','1791032860534558721',NULL,4,NULL,NULL,'sys:post:add','19b2c513a6194b78a15238ead91af2bb',1,1,NULL,NULL,'2024-05-16 17:08:51','2024-06-01 11:30:44',0,NULL,1,'新增岗位'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    ('1791033124633104385','1791032860534558721',NULL,4,NULL,NULL,'sys:post:edit','56263cd6bda14dc0bd7c167076dccb35',1,1,NULL,NULL,'2024-05-16 17:09:07','2024-06-01 11:30:44',0,NULL,1,'修改岗位');
INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                       ('1791033200386428929','1791032860534558721',NULL,4,NULL,NULL,'sys:post:delete','710cfa6f1e894159a2ac6bf224b44206',1,1,NULL,NULL,'2024-05-16 17:09:25','2024-06-01 11:30:44',0,NULL,1,'删除岗位'),
                                                                                                                                                                                                                                                                                       ('1794928523013935106','1','Label',1,'/system/label','system/label/index',NULL,'ef153859d6cd424ba939d31fdce9dab6',1,1,'flyflow:tag',NULL,'2024-05-27 11:08:03','2025-01-07 22:35:31',0,NULL,1,'标签管理'),
                                                                                                                                                                                                                                                                                       ('1795991276805861378','1','Tenant',1,'/system/tenant','system/tenant/index',NULL,'3a230d622a6f49d688a82b326c92631a',1,1,'flyflow:every-user',NULL,'2024-05-30 09:31:03','2025-01-07 22:38:53',0,NULL,1,'租户管理'),
                                                                                                                                                                                                                                                                                       ('1796694330500882433','91',NULL,4,NULL,NULL,'flow:group:add','017a865ef8d140e3997c8e7bf9d8294d',1,1,NULL,NULL,'2024-06-01 08:04:44','2024-06-01 11:02:21',0,'1',1,'新增分组'),
                                                                                                                                                                                                                                                                                       ('1796694510780456961','91',NULL,4,NULL,NULL,'flow:group:edit','0a8bb8a7a94443c8851b9b5de11c87f6',1,1,NULL,NULL,'2024-06-01 08:05:27','2024-06-01 11:02:21',0,'1',1,'编辑分组'),
                                                                                                                                                                                                                                                                                       ('1796694716422987778','91',NULL,4,NULL,NULL,'flow:group:delete','dd64fba3de7d45cc8cfba5eee2058ebe',1,1,NULL,NULL,'2024-06-01 08:06:16','2024-06-01 11:02:21',0,'1',1,'删除分组'),
                                                                                                                                                                                                                                                                                       ('1796697343114256385','91',NULL,4,NULL,NULL,'flow:group:sort','39a32efb96fe40b094691786bc6c9cdf',1,1,NULL,NULL,'2024-06-01 08:16:42','2024-06-01 11:02:21',0,'1',1,'分组排序'),
                                                                                                                                                                                                                                                                                       ('1796707433632419841','91',NULL,4,NULL,NULL,'flow:edit','0744cf7a1f554c27b092c65ca3ab7032',1,1,NULL,NULL,'2024-06-01 08:56:48','2024-06-01 11:02:21',0,NULL,1,'编辑流程'),
                                                                                                                                                                                                                                                                                       ('1796709381148430338','91',NULL,4,NULL,NULL,'flow:stop','2fabd6bd0f894d108ae3fa9027907443',1,1,NULL,NULL,'2024-06-01 09:04:32','2024-06-01 11:02:21',0,NULL,1,'停用流程'),
                                                                                                                                                                                                                                                                                       ('1796710573542920193','91',NULL,4,NULL,NULL,'flow:report','811f97eb71fa43cab3e1f21a4004ff42',1,1,NULL,NULL,'2024-06-01 09:09:17','2024-06-01 11:02:21',0,NULL,1,'查看流程报表');
INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                       ('1796719038520815618','91',NULL,4,NULL,NULL,'flowmain:delete','dcbda6597893487faaabe579cfc6a81d',1,1,NULL,NULL,'2024-06-01 09:42:55','2024-06-01 11:02:21',0,NULL,1,'删除流程'),
                                                                                                                                                                                                                                                                                       ('1796719500464680962','91',NULL,4,NULL,NULL,'flow:clear','40a7485d7fb644abb9a93da854384e77',1,1,NULL,NULL,'2024-06-01 09:44:45','2024-06-01 11:02:21',0,NULL,1,'清理流程'),
                                                                                                                                                                                                                                                                                       ('1796746735800197149','89','flowCreate',1,'/flow/create','flyflow/views/flow/create',NULL,'6976632333664fefaaf96faa5151cc5b',1,1,'flyflow:newlybuild',NULL,'2023-06-09 23:37:38','2025-01-07 22:28:18',0,NULL,1,'创建流程'),
                                                                                                                                                                                                                                                                                       ('1796911038259982337','1722242469999517698',NULL,4,NULL,NULL,'admin:data:handover','168ea183029146e396ea43e04961e3b9',1,1,NULL,NULL,'2024-06-01 22:25:51','2024-06-01 22:25:51',0,NULL,1,'转交'),
                                                                                                                                                                                                                                                                                       ('1796911117406498818','1722242469999517698',NULL,4,NULL,NULL,'admin:data:editform','77e78bd56fb1415f8d09d2813d2a673f',1,1,NULL,NULL,'2024-06-01 22:26:10','2024-06-01 22:26:10',0,NULL,1,'修改表单'),
                                                                                                                                                                                                                                                                                       ('1797072831586492418','2',NULL,4,NULL,NULL,'sys:user:editstatus','6b631408043845ef9c9735b633165bbe',1,1,NULL,NULL,'2024-06-02 09:08:46','2024-06-02 09:08:46',0,NULL,1,'修改状态'),
                                                                                                                                                                                                                                                                                       ('1797077705950625793','1794928523013935106',NULL,4,NULL,NULL,'sys:label:add','17aa2cbc65a842ed868386974fd67bfd',1,1,NULL,NULL,'2024-06-02 09:28:08','2024-06-02 09:28:08',0,NULL,1,'新增标签'),
                                                                                                                                                                                                                                                                                       ('1797077775882256385','1794928523013935106',NULL,4,NULL,NULL,'sys:label:edit','27ebe61d4de24ec5959da5e14b32dc6b',1,1,NULL,NULL,'2024-06-02 09:28:25','2024-06-02 09:28:25',0,NULL,1,'修改标签'),
                                                                                                                                                                                                                                                                                       ('1797077853422354433','1794928523013935106',NULL,4,NULL,NULL,'sys:label:delete','37e7a21cbf414c8c89216e88788e64f0',1,1,NULL,NULL,'2024-06-02 09:28:43','2024-06-02 09:28:43',0,NULL,1,' 删除标签'),
                                                                                                                                                                                                                                                                                       ('1797079063969853442','1795991276805861378',NULL,4,NULL,NULL,'sys:tenant:add','619d60464c704e12aeeb3bbeb7fed52b',1,1,NULL,NULL,'2024-06-02 09:33:32','2024-06-02 09:33:32',0,NULL,1,'新增租户');
INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                       ('1797079135214301185','1795991276805861378',NULL,4,NULL,NULL,'sys:tenant:edit','c73ff23edccc40e08d5b83c6bd88720f',1,1,NULL,NULL,'2024-06-02 09:33:49','2024-06-02 09:33:49',0,NULL,1,'编辑租户'),
                                                                                                                                                                                                                                                                                       ('1800814900041699329','1','DictType',1,'/system/dict','system/dict/index',NULL,'c6c64d94f6b441f48268db1bec946ecf',1,1,'flyflow:bookshelf',NULL,'2024-06-12 16:58:24','2025-01-07 22:45:04',0,NULL,1,'字典管理'),
                                                                                                                                                                                                                                                                                       ('1800815084578492417','1800814900041699329',NULL,4,NULL,NULL,'sys:dict_type:add','63ff96be35f64f0bbfa78af3ed1dcc7c',1,1,NULL,NULL,'2024-06-12 16:59:08','2024-06-12 16:59:08',0,NULL,1,'字典类型新增'),
                                                                                                                                                                                                                                                                                       ('1800815180401561602','1800814900041699329',NULL,4,NULL,NULL,'sys:dict_type:edit','4a3a8d4feec841e2b41a2cd21040bd7e',1,1,NULL,NULL,'2024-06-12 16:59:31','2024-06-12 16:59:31',0,NULL,1,'字典类型编辑'),
                                                                                                                                                                                                                                                                                       ('1800815284697124865','1800814900041699329',NULL,4,NULL,NULL,'sys:dict_type:delete','c70425a044994d5e9aee94ba4f2ff52e',1,1,NULL,NULL,'2024-06-12 16:59:56','2024-06-12 17:00:27',0,NULL,1,'字典类型删除'),
                                                                                                                                                                                                                                                                                       ('1800815374417481729','1800814900041699329',NULL,4,NULL,NULL,'sys:dict:add','ecaef2b6b483491faffa8f9d6481612d',1,1,NULL,NULL,'2024-06-12 17:00:17','2024-06-12 17:00:17',0,NULL,1,'字典数据新增'),
                                                                                                                                                                                                                                                                                       ('1800815503383941121','1800814900041699329',NULL,4,NULL,NULL,'sys:dict:edit','21ecea19099e4e349482335b502cf581',1,1,NULL,NULL,'2024-06-12 17:00:48','2024-06-12 17:00:48',0,NULL,1,'字典数据编辑'),
                                                                                                                                                                                                                                                                                       ('1800815578562646018','1800814900041699329',NULL,4,NULL,NULL,'sys:dict:delete','4c68ec4ee5b94e2f862c4ec588a31b72',1,1,NULL,NULL,'2024-06-12 17:01:06','2024-06-12 17:01:06',0,NULL,1,'字典数据删除'),
                                                                                                                                                                                                                                                                                       ('1852717692813230081','5',NULL,4,NULL,NULL,'sys:dept:sync','979f3f3b325e4a37b29dd5f0c32f105a',1,1,NULL,NULL,'2024-11-02 22:21:34','2024-11-02 22:21:34',0,NULL,1,'同步远程部门数据'),
                                                                                                                                                                                                                                                                                       ('1852718730471464961','2',NULL,4,NULL,NULL,'sys:user:sync','ce97ba0802af4cbdb6efc08467e7f8ad',1,1,NULL,NULL,'2024-11-02 22:25:42','2024-11-02 22:25:42',0,NULL,1,'同步远程的用户数据');
INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                       ('1852720339846881282','1',NULL,4,NULL,NULL,'sys:remote:sync','454a654df07f43279b6acfaaaad99b50',1,1,NULL,NULL,'2024-11-02 22:32:06','2024-11-02 22:32:06',1,NULL,1,'同步远程数据'),
                                                                                                                                                                                                                                                                                       ('1f65962477ffd3a5f2881b2e009d6a12','91',NULL,4,NULL,NULL,'flowmain:setmain','0b6fffe87c4841a182e705fbbbd94870',1,1,NULL,NULL,'2024-06-20 10:58:11','2024-06-20 10:58:11',0,NULL,1,'设为主流程'),
                                                                                                                                                                                                                                                                                       ('2','1','User',1,'/system/user','system/user/index',NULL,'a1c1761e2b1f469f9610f4b753f3fd3e',1,1,'flyflow:address-book',NULL,'2021-08-28 09:12:21','2025-01-07 22:39:46',0,NULL,1,'用户管理'),
                                                                                                                                                                                                                                                                                       ('219369329919442944','1','ApiLog',1,'/system/apilog','system/apilog/list',NULL,'ce7e911b475d4fe693e9f908f66d1dd2',1,1,'flyflow:log',NULL,'2024-11-27 21:16:24','2025-01-07 22:45:47',0,NULL,1,'访问日志'),
                                                                                                                                                                                                                                                                                       ('223273989227081728','1795991276805861378',NULL,4,NULL,NULL,'sys:tenant:perm','ef284cc914aa42858bf13767de63914c',1,1,NULL,NULL,'2024-12-08 15:52:07','2024-12-08 15:52:07',0,NULL,1,'分配租户权限'),
                                                                                                                                                                                                                                                                                       ('263448477419651072','1','WorkDate',1,'/system/workdate','system/workdate/index',NULL,'8ad8169ff91442deb8586fa00b262be8',1,1,'flyflow:plan',NULL,'2025-03-29 12:31:12','2025-03-29 12:34:36',0,NULL,1,'工作日管理'),
                                                                                                                                                                                                                                                                                       ('263471810689339392','263448477419651072',NULL,4,NULL,NULL,'sys:workdate:add','942e899c442949e78b58991b9b7b50dd',1,1,NULL,NULL,'2025-03-29 14:03:55','2025-03-29 14:03:55',0,NULL,1,'新增日期'),
                                                                                                                                                                                                                                                                                       ('263471882911059968','263448477419651072',NULL,4,NULL,NULL,'sys:workdate:edit','b6ffecf439704f5a984ddcee983bc856',1,1,NULL,NULL,'2025-03-29 14:04:12','2025-03-29 14:04:12',0,NULL,1,'编辑日期'),
                                                                                                                                                                                                                                                                                       ('263471963441696768','263448477419651072',NULL,4,NULL,NULL,'sys:workdate:delete','6665a262e97745a980935acc2a621801',1,1,NULL,NULL,'2025-03-29 14:04:31','2025-03-29 14:04:31',0,NULL,1,'删除日期'),
                                                                                                                                                                                                                                                                                       ('265747370530451456','1','MessageTemplate',1,'/system/messageTemplate','system/messageTemplate/index',NULL,'998080c942f347e893b1b3d2f150d347',1,1,'flyflow:text-message',NULL,'2025-04-04 20:46:10','2025-04-04 20:46:10',0,NULL,1,'消息模板');
INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                       ('266074415701581824','265747370530451456',NULL,4,NULL,NULL,'sys:message_template:edit','524d4d4d974846f1a966dea53b89e6f1',1,1,NULL,NULL,'2025-04-05 18:25:44','2025-04-05 18:25:44',0,NULL,1,'编辑模板'),
                                                                                                                                                                                                                                                                                       ('295481154321596416','1','CrossTenant',1,'/system/cross-tenant','system/cross_tenant/index',NULL,'992532e166b5461d8d4e0eb138eab05c',1,1,'flyflow:cross-ring',NULL,'2025-06-25 21:57:37','2025-06-25 21:58:06',0,NULL,1,'跨租户管理'),
                                                                                                                                                                                                                                                                                       ('295684661493657600','295481154321596416',NULL,4,NULL,NULL,'sys:tenant:save_task_recipient','5cb13fb3724a42f989c0d89ef7a4d288',1,1,NULL,NULL,'2025-06-26 11:26:17','2025-06-26 11:26:17',0,NULL,1,'设置租户默认任务接收人'),
                                                                                                                                                                                                                                                                                       ('295684783002644480','295481154321596416',NULL,4,NULL,NULL,'sys:external_tenant_config:save_task_recipient','97b95bdeee3f43c198da4ceebeb47b68',1,1,NULL,NULL,'2025-06-26 11:26:46','2025-06-26 11:26:46',0,NULL,1,'添加配置'),
                                                                                                                                                                                                                                                                                       ('295684876061667328','295481154321596416',NULL,4,NULL,NULL,'sys:external_tenant_config:delete_task_recipient','ba5347be586e40659e75bcdfa7324fff',1,1,NULL,NULL,'2025-06-26 11:27:08','2025-06-26 11:27:08',0,NULL,1,'删除配置'),
                                                                                                                                                                                                                                                                                       ('295684955296264192','295481154321596416',NULL,4,NULL,NULL,'sys:external_tenant_config:update_task_recipient','8ca0a09274be41c48c7ff943a04ca2ac',1,1,NULL,NULL,'2025-06-26 11:27:27','2025-06-26 11:27:27',0,NULL,1,'修改配置'),
                                                                                                                                                                                                                                                                                       ('3','1','role',1,'/system/role','system/role/index',NULL,'688c55a7733543e4bff4cdf2e68284ef',1,2,'flyflow:permissions',NULL,'2021-08-28 09:12:21','2025-01-07 22:36:53',0,NULL,1,'角色管理'),
                                                                                                                                                                                                                                                                                       ('303792422790033408','1','AgentUser',1,'/system/agent-user','system/agent_user/index',NULL,'04248bfb6371439497bd96c3587e9602',1,1,'flyflow:exchange',NULL,'2025-07-18 20:23:38','2025-07-19 09:12:14',0,NULL,1,'代理用户配置'),
                                                                                                                                                                                                                                                                                       ('303829175517204480','303792422790033408',NULL,4,NULL,NULL,'sys:agent_user:add','8a1ad3eaae3540dd92cd5bdd10cfb208',1,1,NULL,NULL,'2025-07-18 22:49:40','2025-07-18 22:49:40',0,NULL,1,'新增'),
                                                                                                                                                                                                                                                                                       ('303829315829256192','303792422790033408',NULL,4,NULL,NULL,'sys:agent_user:edit','46b2370fc4b749d18394e54d91c8b004',1,1,NULL,NULL,'2025-07-18 22:50:14','2025-07-18 22:50:14',0,NULL,1,'编辑');
INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                       ('303829367758934016','303792422790033408',NULL,4,NULL,NULL,'sys:agent_user:delete','aadcfc5926394daba33fcd4335173eb7',1,1,NULL,NULL,'2025-07-18 22:50:26','2025-07-18 22:50:26',0,NULL,1,'删除'),
                                                                                                                                                                                                                                                                                       ('31','2',NULL,4,NULL,NULL,'sys:user:add','c8bf47cc2d6f4c9db00f55b13115f1b8',1,1,NULL,NULL,'2022-10-23 11:04:08','2024-06-01 11:30:44',0,NULL,1,'用户新增'),
                                                                                                                                                                                                                                                                                       ('32','2',NULL,4,NULL,NULL,'sys:user:edit','6943b97336544b4780cdad12ee3f40dc',1,2,NULL,NULL,'2022-10-23 11:04:08','2024-06-01 11:30:44',0,NULL,1,'用户编辑'),
                                                                                                                                                                                                                                                                                       ('325772356220448768','0',NULL,2,'/contract','Layout',NULL,'cc0d28de9a30463ab61d40a3aa614678',1,1,'flyflow:dianziqian',NULL,'2025-09-17 12:04:02','2025-09-17 12:04:02',0,NULL,1,'合同管理'),
                                                                                                                                                                                                                                                                                       ('325772613922680832','325772356220448768','ContractSeal',1,'/contract/seal','contract/seal/index',NULL,'4720fe23115c4ce29b56a6438490669c',1,1,'flyflow:seal',NULL,'2025-09-17 12:05:04','2025-09-23 21:08:03',0,NULL,1,'印章管理'),
                                                                                                                                                                                                                                                                                       ('328082480486232064','325772356220448768','FinishedContract',1,'/contract/finished','contract/finished/index',NULL,'1533752c18f04bbfaa5e123a45d5d485',1,1,'flyflow:edit-one',NULL,'2025-09-23 21:03:39','2025-09-23 21:03:39',0,NULL,1,'已签署合同'),
                                                                                                                                                                                                                                                                                       ('336777149021794304','1722242469999517698',NULL,4,NULL,NULL,'admin:data:cancel','d81620976afd485180f1e7cf02364118',1,1,NULL,NULL,'2025-10-17 20:53:09','2025-10-17 20:53:09',0,NULL,1,'管理员撤销流程'),
                                                                                                                                                                                                                                                                                       ('36684d49802a7b760780bf9c3ab8372e','b0c14a2f6ec3a46b88ae50a05445f4e9',NULL,4,NULL,NULL,'sys:people_relation_detail:delete','a5882605c8504ae4bb3d9f30bc1960e6',1,1,NULL,NULL,'2024-06-28 21:20:48','2024-06-28 21:20:48',0,NULL,1,'删除人员数据'),
                                                                                                                                                                                                                                                                                       ('4','1','menu',1,'/system/menu','system/menu/index',NULL,'dd648a3583204d99b243a0c0d020c21a',1,3,'flyflow:application-menu',NULL,'2021-08-28 09:12:21','2025-01-07 22:36:19',0,NULL,0,'菜单管理'),
                                                                                                                                                                                                                                                                                       ('5','1','dept',1,'/system/dept','system/dept/index',NULL,'fea6715b201d44d4adcecddb5d48ba18',1,4,'flyflow:branch-one',NULL,'2021-08-28 09:12:21','2025-01-07 23:08:48',0,NULL,1,'部门管理');
INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                       ('70','3',NULL,4,NULL,NULL,'sys:role:add','dd829857cb5844f9af6516cb60f1c200',1,1,NULL,NULL,'2023-05-20 23:39:09','2024-06-01 11:30:44',0,NULL,1,'角色新增'),
                                                                                                                                                                                                                                                                                       ('71','3',NULL,4,NULL,NULL,'sys:role:edit','fbdb786c428c4d4ea4af3a9cd4530bae',1,2,NULL,NULL,'2023-05-20 23:40:31','2024-06-01 11:30:44',0,NULL,1,'角色编辑'),
                                                                                                                                                                                                                                                                                       ('72','3',NULL,4,NULL,NULL,'sys:role:delete','09b27c03bdb34e16b089f972acb691e8',1,3,NULL,NULL,'2023-05-20 23:41:08','2024-06-01 11:30:44',0,NULL,1,'角色删除'),
                                                                                                                                                                                                                                                                                       ('73','4',NULL,4,NULL,NULL,'sys:menu:add','778bb0bd6c094e5b8fe73187c8754f05',1,1,NULL,NULL,'2023-05-20 23:41:35','2024-06-01 11:30:44',0,NULL,0,'菜单新增'),
                                                                                                                                                                                                                                                                                       ('74','4',NULL,4,NULL,NULL,'sys:menu:edit','1327a37489854dab9e63d593242908a8',1,3,NULL,NULL,'2023-05-20 23:41:58','2024-06-01 11:30:44',0,NULL,0,'菜单编辑'),
                                                                                                                                                                                                                                                                                       ('75','4',NULL,4,NULL,NULL,'sys:menu:delete','bd9aac211ab04413bf8e020eef4171fb',1,3,NULL,NULL,'2023-05-20 23:44:18','2024-06-01 11:30:44',0,NULL,0,'菜单删除'),
                                                                                                                                                                                                                                                                                       ('76','5',NULL,4,NULL,NULL,'sys:dept:add','45fdfaa0c84844eb8f6b5bd9ed2f2555',1,1,NULL,NULL,'2023-05-20 23:45:00','2024-06-01 11:30:44',0,NULL,1,'部门新增'),
                                                                                                                                                                                                                                                                                       ('77','5',NULL,4,NULL,NULL,'sys:dept:edit','2a42e9ddd7a349d49a5c67086d94eace',1,2,NULL,NULL,'2023-05-20 23:46:16','2024-06-01 11:30:44',0,NULL,1,'部门编辑'),
                                                                                                                                                                                                                                                                                       ('78','5',NULL,4,NULL,NULL,'sys:dept:delete','64039fc226c347b59a9869fc4f01e59c',1,3,NULL,NULL,'2023-05-20 23:46:36','2024-06-01 11:30:44',0,NULL,1,'部门删除'),
                                                                                                                                                                                                                                                                                       ('7819ab8be964541bbb800773d5f91382','b0c14a2f6ec3a46b88ae50a05445f4e9',NULL,4,NULL,NULL,'sys:people_relation_biz:edit','3b932d01226543fbbcc4d488470e6535',1,1,NULL,NULL,'2024-06-28 16:16:00','2024-06-28 16:16:00',0,NULL,1,'修改人员关联');
INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                       ('88','2',NULL,4,NULL,NULL,'sys:user:reset_pwd','1c4c899639fa47eabf0efbb9685685fa',1,4,NULL,NULL,'2023-05-21 00:49:18','2024-06-01 11:30:44',0,NULL,1,'重置密码'),
                                                                                                                                                                                                                                                                                       ('89','0','flow',2,'/flow','Layout',NULL,'daf54935aca5400aa8582f1e6dd9c8b5',1,2,'flyflow:clue',NULL,'2023-06-09 23:33:13','2025-01-07 22:21:11',0,NULL,1,'流程管理'),
                                                                                                                                                                                                                                                                                       ('90','89','flowList',1,'/flow/list','flyflow/views/flow/list',NULL,'a8a25b842a164e1886bc70bc2a6aee06',1,3,'flyflow:list-view',NULL,'2023-06-09 23:35:14','2025-01-07 22:29:22',0,NULL,1,'流程列表'),
                                                                                                                                                                                                                                                                                       ('91','89','flowGroup',1,'/flow/group','flyflow/views/flow/group',NULL,'6976632333664fefaaf96faa5151cc5a',1,1,'flyflow:connection-box',NULL,'2023-06-09 23:37:38','2025-01-07 22:26:38',0,NULL,1,'流程组'),
                                                                                                                                                                                                                                                                                       ('920','89','report',1,'/report/index','flyflow/views/report/index',NULL,'a8a25b842a164e1886bc702c2a6aee06',0,3,NULL,NULL,'2023-06-09 23:35:14','2024-06-01 11:30:44',0,NULL,1,'流程报表'),
                                                                                                                                                                                                                                                                                       ('95','0','task',2,'/task','Layout',NULL,'065e772414ca4d79af29128e35ee7ec0',1,3,'flyflow:list',NULL,'2023-06-17 23:14:09','2025-01-07 22:21:51',0,NULL,1,'任务管理'),
                                                                                                                                                                                                                                                                                       ('96','95','taskPending',1,'/task/pending','flyflow/views/task/pending',NULL,'1c8bfba8eb7c41c4a7a3e52c02be6173',1,1,'flyflow:file-editing',NULL,'2023-06-18 15:01:34','2025-01-07 22:31:00',0,NULL,1,'待办任务'),
                                                                                                                                                                                                                                                                                       ('97','95','taskStarted',1,'/task/started','flyflow/views/task/started',NULL,'bd7490f33c7748a29ff651a20b204345',1,2,'flyflow:folder-success-one',NULL,'2023-06-18 22:07:38','2025-01-07 22:32:32',0,NULL,1,'我的发起'),
                                                                                                                                                                                                                                                                                       ('98','95','taskCC',1,'/task/cc','flyflow/views/task/cc',NULL,'433234e2db04462cb7226b2d0dc0b70e',1,3,'flyflow:send',NULL,'2023-06-22 23:38:52','2025-01-07 22:33:01',0,NULL,1,'抄送给我'),
                                                                                                                                                                                                                                                                                       ('99','95','taskCompleted',1,'/task/completed','flyflow/views/task/completed',NULL,'0e58d537ef3543e29ed2575f288fae5f',1,4,'flyflow:file-success',NULL,'2023-06-23 10:19:04','2025-01-07 22:31:37',0,NULL,1,'我的已办');
INSERT INTO `flyflow`.`flyflow_menu_template` (`id`,`parent_id_col`,`name_col`,`type_col`,`path_col`,`component_col`,`perm_col`,`unique_id_col`,`visible_col`,`sort_col`,`icon_col`,`redirect_col`,`create_time`,`update_time`,`del_flag`,`tenant_id`,`is_tenant_col`,`title_col`) VALUES
                                                                                                                                                                                                                                                                                       ('a937d7b648f5ce7c7b4bc0ba92933072','b0c14a2f6ec3a46b88ae50a05445f4e9',NULL,4,NULL,NULL,'sys:people_relation_detail:add','475c6f94703e4f0f8d898386a5304b64',1,1,NULL,NULL,'2024-06-28 21:20:16','2024-06-28 21:20:16',0,NULL,1,'新增人员数据'),
                                                                                                                                                                                                                                                                                       ('b0c14a2f6ec3a46b88ae50a05445f4e9','1','PeopleRelation',1,'/system/people_relation','system/people_relation/index',NULL,'6f0b742898ed4c3dae57ed2af5ebe862',1,1,'flyflow:user-to-user-transmission',NULL,'2024-06-28 10:06:06','2025-01-07 22:46:55',0,NULL,1,'业务人员关联'),
                                                                                                                                                                                                                                                                                       ('b52880fc045e34f74b9b7f83e6d5fb99','b0c14a2f6ec3a46b88ae50a05445f4e9',NULL,4,NULL,NULL,'sys:people_relation_detail:edit','6e27f8094b1b423f821abca94aee8641',1,1,NULL,NULL,'2024-06-28 21:20:33','2024-06-28 21:20:33',0,NULL,1,'编辑人员数据'),
                                                                                                                                                                                                                                                                                       ('f365d76da94cea50af4ea7042dcb6cb8','b0c14a2f6ec3a46b88ae50a05445f4e9',NULL,4,NULL,NULL,'sys:people_relation_biz:add','fcb40c810d2645839870ded3b12a6985',1,1,NULL,NULL,'2024-06-28 16:15:39','2024-06-28 16:15:39',0,NULL,1,'新增人员关联'),
                                                                                                                                                                                                                                                                                       ('f53bca2cfaae884842dd1989f1135cb1','b0c14a2f6ec3a46b88ae50a05445f4e9',NULL,4,NULL,NULL,'sys:people_relation_biz:delete','fe29763fa3e84bf1b660aafee668bfd5',1,1,NULL,NULL,'2024-06-28 16:16:19','2024-06-28 16:16:19',0,NULL,1,'删除人员关联');INSERT INTO `flyflow`.`flyflow_message_template` (`id`,`del_flag`,`create_time`,`update_time`,`title_col`,`content_col`,`tenant_id`,`type_col`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('1',0,'2025-04-04 22:42:39','2025-04-04 22:42:42','『${startUser.name}』提交的『${processInstanceRecord.name}』待您处理','『${startUser.name}』提交的任务『${processInstanceRecord.name}』需要您来处理，请及时查看','default','TodoTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('2',0,'2025-04-04 23:00:00','2025-04-04 23:00:23','『${startUser.name}』提交的『${processInstanceRecord.name}』抄送给您','『${startUser.name}』提交的任务『${processInstanceRecord.name}』抄送给您，请及时查看','default','CopyTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('3',0,'2025-04-04 23:01:58','2025-04-04 23:02:01','任务超时提醒','『${startUser.name}』提交给您的的任务『${processInstanceRecord.name}』已超时，请及时处理','default','ExpiredTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('4',0,'2025-04-04 23:02:46','2025-04-04 23:02:48','您提交的流程『${processInstanceRecord.name}』已结束','您发起的流程『${processInstanceRecord.name}』已结束，请查看','default','ProcessEndAlertStarter'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('5',0,'2025-04-04 23:03:29','2025-04-04 23:03:31','催办任务','『${startUser.name}』提醒您审批他的『${processInstanceRecord.name}』:『${remark}』','default','UrgeTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('6',0,'2025-05-14 23:04:32','2025-05-14 23:04:32','您收到一条新的评论','『${currentUser.name}』在流程『${processInstanceRecord.name}』中添加评论:${remark}，请查看','default','ProcessComment');INSERT INTO `flyflow`.`flyflow_message_template_variable` (`id`,`del_flag`,`create_time`,`update_time`,`name_col`,`key_col`,`tenant_id`,`type_col`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('1',0,'2025-04-05 11:27:29','2025-04-05 11:27:29','发起人','startUser.name','default','TodoTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('10',0,'2025-04-05 11:28:23','2025-04-05 11:28:23','催办意见','remark','default','UrgeTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('11',0,'2025-05-14 23:04:32','2025-05-14 23:04:32','评论人','currentUser.name','default','ProcessComment'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('12',0,'2025-05-14 23:04:32','2025-05-14 23:04:32','流程名称','processInstanceRecord.name','default','ProcessComment'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('13',0,'2025-05-14 23:04:32','2025-05-14 23:04:32','评论内容','remark','default','ProcessComment'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('2',0,'2025-04-05 11:27:29','2025-04-05 11:27:29','流程名称','processInstanceRecord.name','default','TodoTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('3',0,'2025-04-05 11:27:51','2025-04-05 11:27:51','发起人','startUser.name','default','CopyTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('4',0,'2025-04-05 11:27:51','2025-04-05 11:27:51','流程名称','processInstanceRecord.name','default','CopyTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('5',0,'2025-04-05 11:28:00','2025-04-05 11:28:00','发起人','startUser.name','default','ExpiredTask'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              ('6',0,'2025-04-05 11:28:00','2025-04-05 11:28:00','流程名称','processInstanceRecord.name','default','ExpiredTask');
INSERT INTO `flyflow`.`flyflow_message_template_variable` (`id`,`del_flag`,`create_time`,`update_time`,`name_col`,`key_col`,`tenant_id`,`type_col`) VALUES
                                                                                                                                                        ('7',0,'2025-04-05 11:28:07','2025-04-05 11:28:07','流程名称','processInstanceRecord.name','default','ProcessEndAlertStarter'),
                                                                                                                                                        ('8',0,'2025-04-05 11:28:23','2025-04-05 11:28:23','发起人','startUser.name','default','UrgeTask'),
                                                                                                                                                        ('9',0,'2025-04-05 11:28:23','2025-04-05 11:28:23','流程名称','processInstanceRecord.name','default','UrgeTask');INSERT INTO `flyflow`.`flyflow_role` (`id`,`del_flag`,`create_time`,`update_time`,`name_col`,`key_col`,`status_col`,`tenant_id`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                                              ('1',0,'2023-06-08 22:49:41','2023-06-08 22:49:43','超级管理员','ROOT',1,'1'),
                                                                                                                                                                                                                                                                                                                                                                                                              ('2',1,'2023-06-08 23:01:30','2023-12-03 22:31:39','系统管理员','ADMIN',1,'1'),
                                                                                                                                                                                                                                                                                                                                                                                                              ('32',1,'2023-06-10 23:39:23','2023-06-10 23:41:17','测试角色','test',1,'1'),
                                                                                                                                                                                                                                                                                                                                                                                                              ('33',0,'2023-06-10 23:44:17','2023-06-10 23:44:17','测试','ts',1,'1');INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('02b68544480bd1b331071491a3577899','ROOT','45fdfaa0c84844eb8f6b5bd9ed2f2555',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('03d92ca19da3a6e8d8505bba3031a979','ROOT','ef153859d6cd424ba939d31fdce9dab6',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('06bca8f6ab8d36430d4bb519f1dcf74e','ROOT','6b631408043845ef9c9735b633165bbe',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('0e9cbf5e0b6932a0028f1c6392dd7aae','ROOT','c70425a044994d5e9aee94ba4f2ff52e',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('1452f266e0641a8bc4b26d540ad23896','ROOT','fea6715b201d44d4adcecddb5d48ba18',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('172eb2d0d15db695925bc5d3ffc2267d','ROOT','619d60464c704e12aeeb3bbeb7fed52b',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('1b44036d8428d7d48ae83a595e852bc5','ROOT','3eb3be77371b4472bd6dfaad2a48ab94',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('1b5f4a5c24ce3b1e39a8eec424f12752','ROOT','6943b97336544b4780cdad12ee3f40dc',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('2058a7dbc641fec6b665db5a147946de','ROOT','17aa2cbc65a842ed868386974fd67bfd',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         ('21d671005000a01422e593e7df2a9137','ROOT','4a3a8d4feec841e2b41a2cd21040bd7e',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');
INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('223352602e12dd8bc641e49882df7351','ROOT','811f97eb71fa43cab3e1f21a4004ff42',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('23a72de2867c8086215eb1714906a45d','ROOT','a1c1761e2b1f469f9610f4b753f3fd3e',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('25163de9012f208f56ad50038dbeb615','ROOT','bd9aac211ab04413bf8e020eef4171fb',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('263472055418589186','ROOT','8ad8169ff91442deb8586fa00b262be8',0,'2025-03-29 14:04:53','2025-03-29 14:04:53','1'),
                                                                                                                                    ('263472055422783488','ROOT','942e899c442949e78b58991b9b7b50dd',0,'2025-03-29 14:04:53','2025-03-29 14:04:53','1'),
                                                                                                                                    ('263472055422783489','ROOT','b6ffecf439704f5a984ddcee983bc856',0,'2025-03-29 14:04:53','2025-03-29 14:04:53','1'),
                                                                                                                                    ('263472055422783490','ROOT','6665a262e97745a980935acc2a621801',0,'2025-03-29 14:04:53','2025-03-29 14:04:53','1'),
                                                                                                                                    ('266074804224155650','ROOT','998080c942f347e893b1b3d2f150d347',0,'2025-04-05 18:27:17','2025-04-05 18:27:17','1'),
                                                                                                                                    ('266074804228349952','ROOT','524d4d4d974846f1a966dea53b89e6f1',0,'2025-04-05 18:27:17','2025-04-05 18:27:17','1'),
                                                                                                                                    ('2828e59d8c3476563e383e744f2b2dc2','ROOT','dd648a3583204d99b243a0c0d020c21a',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');
INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('295481335641358337','ROOT','992532e166b5461d8d4e0eb138eab05c',0,'2025-06-25 21:58:20','2025-06-25 21:58:20','1'),
                                                                                                                                    ('295685002117279746','ROOT','5cb13fb3724a42f989c0d89ef7a4d288',0,'2025-06-26 11:27:38','2025-06-26 11:27:38','1'),
                                                                                                                                    ('295685002117279747','ROOT','97b95bdeee3f43c198da4ceebeb47b68',0,'2025-06-26 11:27:38','2025-06-26 11:27:38','1'),
                                                                                                                                    ('295685002121474048','ROOT','ba5347be586e40659e75bcdfa7324fff',0,'2025-06-26 11:27:38','2025-06-26 11:27:38','1'),
                                                                                                                                    ('295685002121474049','ROOT','8ca0a09274be41c48c7ff943a04ca2ac',0,'2025-06-26 11:27:38','2025-06-26 11:27:38','1'),
                                                                                                                                    ('303829445018013698','ROOT','04248bfb6371439497bd96c3587e9602',0,'2025-07-18 22:50:45','2025-07-18 22:50:45','1'),
                                                                                                                                    ('303829445022208000','ROOT','8a1ad3eaae3540dd92cd5bdd10cfb208',0,'2025-07-18 22:50:45','2025-07-18 22:50:45','1'),
                                                                                                                                    ('303829445022208001','ROOT','46b2370fc4b749d18394e54d91c8b004',0,'2025-07-18 22:50:45','2025-07-18 22:50:45','1'),
                                                                                                                                    ('303829445022208002','ROOT','aadcfc5926394daba33fcd4335173eb7',0,'2025-07-18 22:50:45','2025-07-18 22:50:45','1'),
                                                                                                                                    ('30a4cd93cf5a6bda59585c4fbdd22129','ROOT','454a654df07f43279b6acfaaaad99b50',1,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');
INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('315cdc03229832665494173a05643e1d','ROOT','502b4bc8119946ab9c04eb69044e987a',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('328464009882865664','ROOT','cc0d28de9a30463ab61d40a3aa614678',0,'2025-09-24 22:19:43','2025-09-24 22:19:43','1'),
                                                                                                                                    ('328464009887059968','ROOT','4720fe23115c4ce29b56a6438490669c',0,'2025-09-24 22:19:43','2025-09-24 22:19:43','1'),
                                                                                                                                    ('328464009891254272','ROOT','1533752c18f04bbfaa5e123a45d5d485',0,'2025-09-24 22:19:43','2025-09-24 22:19:43','1'),
                                                                                                                                    ('32c44d4954c73ac00342a6b3ad61e5fd','ROOT','fbdb786c428c4d4ea4af3a9cd4530bae',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('336777221990100994','ROOT','d81620976afd485180f1e7cf02364118',0,'2025-10-17 20:53:27','2025-10-17 20:53:27','1'),
                                                                                                                                    ('3390dc162a83c053ca788077e4cd62c0','ROOT','6e27f8094b1b423f821abca94aee8641',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('344f029f3f4668059a524ec88919c315','ROOT','6f0b742898ed4c3dae57ed2af5ebe862',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('39257d7cbea68dd0e702875cf4214cef','ROOT','3b932d01226543fbbcc4d488470e6535',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('3983dabcd50d3b8233af238e1775599a','ROOT','168ea183029146e396ea43e04961e3b9',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');
INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('3b243ff62fc8a517df86e43d8ac760f4','ROOT','daf54935aca5400aa8582f1e6dd9c8b5',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('3cb0a6fa4985b666d20ea33714e8cda9','ROOT','64039fc226c347b59a9869fc4f01e59c',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('3cef654c357404b55b3e30db4c241d3b','ROOT','a5882605c8504ae4bb3d9f30bc1960e6',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('3dc8d15a4340a6ec4cf739d46212363f','ROOT','56263cd6bda14dc0bd7c167076dccb35',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('3e913a08671b2be1a136c3ef0c32b26c','ROOT','39a32efb96fe40b094691786bc6c9cdf',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('3eb28be103c4a62b1f4c320f458f39e0','ROOT','6976632333664fefaaf96faa5151cc5b',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('3f6706c5bcc15fecd99d346eb0da4e24','ROOT','0b6fffe87c4841a182e705fbbbd94870',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('40f9079c0b1ab09dbd17fefb0c164df7','ROOT','a8a25b842a164e1886bc702c2a6aee06',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('4414fddcae6ba507f3032c345da780e1','ROOT','4c68ec4ee5b94e2f862c4ec588a31b72',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('4576c7b56ff4b3fea50bd70397c03e02','ROOT','1c8bfba8eb7c41c4a7a3e52c02be6173',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');
INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('497d7cf2bb9d0d5ae4fad0208a07468d','ROOT','fe29763fa3e84bf1b660aafee668bfd5',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('52dd6bf2bb87c60b35799cf936bfc937','ROOT','19b2c513a6194b78a15238ead91af2bb',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('59f79767cf0959d17cfc9c6c1cd8b1cf','ROOT','4b2bc89a23f34e5585e3eb539294226c',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('5ee4e7734987f21ea9203fcc8ae72aef','ROOT','c8bf47cc2d6f4c9db00f55b13115f1b8',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('65b4a304b720180bd3412688bdd4f558','ROOT','688c55a7733543e4bff4cdf2e68284ef',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('66e5415d141b72d9947499631a6922f4','ROOT','6976632333664fefaaf96faa5151cc5a',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('682cf449850b13d3006a17f7365cfdef','ROOT','0e58d537ef3543e29ed2575f288fae5f',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('69faa0bf0f6f08f58eddbad4b73c552c','ROOT','fcb40c810d2645839870ded3b12a6985',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('6b2b398b80c926f0bc44f430db26a504','ROOT','0a8bb8a7a94443c8851b9b5de11c87f6',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('774e98b1264d6d40ec2562a2b373a64b','ROOT','ecaef2b6b483491faffa8f9d6481612d',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');
INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('7d02d0ddcec785e9270f20a5dcc5e6b4','ROOT','c73ff23edccc40e08d5b83c6bd88720f',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('7ea25e9028ddb2bccf46350f38e49206','ROOT','0c95fef0133d4547944a134b2ff78a9c',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('8165123e85ab786c7c79d9a9a520f9d7','ROOT','21ecea19099e4e349482335b502cf581',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('874d58cca6ff46321cf4cb415dd3fe14','ROOT','dd829857cb5844f9af6516cb60f1c200',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('8f561f9f947f56adbed2a308ae896275','ROOT','c6c64d94f6b441f48268db1bec946ecf',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('8f57d381b58c2e2978355f8643529e57','ROOT','979f3f3b325e4a37b29dd5f0c32f105a',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('90681fc707f7abb33c1c1abd0021f303','ROOT','70ece89aa2eb4417b798dd13ce776bb0',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('924a96d0bb502b520f0fe5c95dd64196','ROOT','77e78bd56fb1415f8d09d2813d2a673f',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('94bb1821ec6be847f11e35efd5e6e6fb','ROOT','065e772414ca4d79af29128e35ee7ec0',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('98525814c7368339acedc89c320b7fa6','ROOT','dd64fba3de7d45cc8cfba5eee2058ebe',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');
INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('9ea1e5af1329761f289a42bbdfd30db4','ROOT','433234e2db04462cb7226b2d0dc0b70e',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('a08866fc6fb1dc4b19b81ea11ac06cb1','ROOT','27ebe61d4de24ec5959da5e14b32dc6b',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('a819e028bce3c2b6b06df5547d5ebe4e','ROOT','8cf32124c97d4edba118717ec6579247',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('af0ba60f4d5b9e3193eebda867110158','ROOT','2a42e9ddd7a349d49a5c67086d94eace',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('b377f1ea3ce16069311fdc213f4218d5','ROOT','475c6f94703e4f0f8d898386a5304b64',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('b771932b40ab2c99870b1a6f22a50de6','ROOT','2fabd6bd0f894d108ae3fa9027907443',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('b86a35b32ec12bd310fd7bfac8eb0606','ROOT','a8a25b842a164e1886bc70bc2a6aee06',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('b8b60c969da735bb0b1b3456690ea7e1','ROOT','1327a37489854dab9e63d593242908a8',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('bf62091fb29880e1dbcaae2e413e9fd8','ROOT','63ff96be35f64f0bbfa78af3ed1dcc7c',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('c069ec0b7a3369c4213dbde86ba84dc2','ROOT','1c4c899639fa47eabf0efbb9685685fa',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');
INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('c46a53528b3c8391089f753bfc12b8ae','ROOT','0744cf7a1f554c27b092c65ca3ab7032',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('cabc18ee9110c8b19564e471a06abeca','ROOT','37e7a21cbf414c8c89216e88788e64f0',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('d14da8feace8428fd5c3473542bdf036','ROOT','3f61eb138f1f4c59a66ac2674c03ec1e',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('d26e03651d4d39749cd8efb30d77a0df','ROOT','09b27c03bdb34e16b089f972acb691e8',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('d62b8811014048924269a70a939b3108','ROOT','40a7485d7fb644abb9a93da854384e77',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('d6ef462d96c9efabf8589e482e0e3f1d','ROOT','dcbda6597893487faaabe579cfc6a81d',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('e17169e57c75a6bb6bad3a765320cf09','ROOT','bd7490f33c7748a29ff651a20b204345',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('e7e72c01de75a72543d44e9474918808','ROOT','017a865ef8d140e3997c8e7bf9d8294d',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('e92bee703d505ee5fa44555747ca79d7','ROOT','ce97ba0802af4cbdb6efc08467e7f8ad',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('ef72d808a9974e8151765fe64990412b','ROOT','778bb0bd6c094e5b8fe73187c8754f05',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');
INSERT INTO `flyflow`.`flyflow_role_menu` (`id`,`role_id_col`,`menu_id_col`,`del_flag`,`create_time`,`update_time`,`tenant_id`) VALUES
                                                                                                                                    ('f1a75c738ba06d36a6f75d18511708ed','ROOT','3a230d622a6f49d688a82b326c92631a',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('f5ea4611ae2feb96e40c8e10b87b72ae','ROOT','f438d04126634917b84924eea27d533a',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('f87dda789dfa48be6c31e04ac9f3054b','ROOT','710cfa6f1e894159a2ac6bf224b44206',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('fb0eeeecfa87804ab1cc77748b29bf09','ROOT','ce7e911b475d4fe693e9f908f66d1dd2',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1'),
                                                                                                                                    ('ffe2cec5ad49f86f8a66d65734de97e4','ROOT','ef284cc914aa42858bf13767de63914c',0,'2024-12-08 10:11:36','2024-12-08 10:11:36','1');INSERT INTO `flyflow`.`flyflow_tenant` (`id`,`del_flag`,`create_time`,`update_time`,`name_col`,`admin_id_col`,`status_col`,`tenant_id`,`admin_phone_col`,`admin_name_col`,`default_external_task_recipient_id_col`,`default_external_task_recipient_content_col`) VALUES
    ('1795267175501979649',0,'2024-05-28 09:33:44','2024-05-28 09:33:44','FlyFlow','225179802422190080',1,'1','18912914889','宇文荒雪',NULL,NULL);INSERT INTO `flyflow`.`flyflow_user` (`id`,`name_col`,`pinyin_col`,`py_col`,`avatar_url_col`,`del_flag`,`create_time`,`password_key_col`,`update_time`,`password_col`,`email_col`,`phone_col`,`status_col`,`parent_id_col`,`tenant_id`,`is_fs_account_col`,`is_dd_account_col`,`is_qw_account_col`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179799905607680','段博雅','duanboya','dby',NULL,0,'2024-12-13 22:05:08','126e0d365dcb45e89d8035d27779e7ce','2024-12-13 22:05:08','8dc6182d36d1085f00e69236f68cd2d5',NULL,'18959010160',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179800341815296','陆淮宁','luhuaining','lhn',NULL,0,'2024-12-13 22:05:08','c44fcc51e24d4633aed5020d616c64c1','2024-12-13 22:05:08','5e3408144a07a4aa5cd05c4811083e93',NULL,'18927141271',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179800597667840','骆成言','luochengyan','lcy',NULL,0,'2024-12-13 22:05:08','812294eea8c84799982d6c62bac1de2c','2024-12-13 22:05:08','41f784a1aafa6b2cee89b878b661cf72',NULL,'18956632480',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179800845131776','晏不寐','yanbumei','ybm',NULL,0,'2024-12-13 22:05:08','9623ab08f3364b3ca1b7392cb639cd33','2024-12-13 22:05:08','41aab0e2b49b332a47d3bd2509ad5bd8',NULL,'18944948844',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179801092595712','唐贞翌','tangzhenyi','tzy',NULL,0,'2024-12-13 22:05:08','3495e8d966a34b7ca1af68db1e1eeb10','2024-12-13 22:05:08','e351571af51d82c21d6ca3c48c89ae8a',NULL,'18925883861',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179801344253952','程恨风','chenghenfeng','chf',NULL,0,'2024-12-13 22:05:08','9e6dde10bcae4789821f56604c09ddd1','2024-12-13 22:05:08','a56152382b870fe4b2aca07b23ef3923',NULL,'18994612969',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179801604300800','苏瑾珏','sujinjue','sjj',NULL,0,'2024-12-13 22:05:08','6dba91da07a94e7c8634d3aa8edeafee','2024-12-13 22:05:08','0dac3f9ae3ec8b214d5e931267dfed50',NULL,'18953151296',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179801864347648','顾潇然','guxiaoran','gxr',NULL,0,'2024-12-13 22:05:08','5a8069c2003146589691425e55b55082','2024-12-13 22:05:08','a23ac822b640bdec848bffade21683cb',NULL,'18912825929',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179802136977408','柳云','liuyun','ly',NULL,0,'2024-12-13 22:05:08','77be887d9cfb472abb9d8c6169a1c8cc','2024-12-13 22:05:08','32c4c763148ee8260192aa013d5b2822',NULL,'18974514487',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                                                                                                                                                                          ('225179802422190080','宇文荒雪','yuwenhuangxue','ywhx',NULL,0,'2024-12-13 22:05:09','42a6d63876184ed6ba36b5d4ca4045e6','2024-12-13 22:05:09','c7ca691af59ce491196413fe9a9479f0',NULL,'18912914889',1,NULL,'1',0,0,0);
INSERT INTO `flyflow`.`flyflow_user` (`id`,`name_col`,`pinyin_col`,`py_col`,`avatar_url_col`,`del_flag`,`create_time`,`password_key_col`,`update_time`,`password_col`,`email_col`,`phone_col`,`status_col`,`parent_id_col`,`tenant_id`,`is_fs_account_col`,`is_dd_account_col`,`is_qw_account_col`) VALUES
                                                                                                                                                                                                                                                                                                        ('225179802673848320','神傲冥','shenaoming','sam',NULL,0,'2024-12-13 22:05:09','c090287a75744edcad60192a95d78ac3','2024-12-13 22:05:09','7f82fc20d78e0eff6ceb0d7a8d7bb628',NULL,'18973658999',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225179802921312256','习羽皇','xiyuhuang','xyh',NULL,0,'2024-12-13 22:05:09','c3d6488a37b84875a6488e5ac069a9ee','2024-12-13 22:05:09','b6ceeb5ec7370bbef594fd84a5269f1c',NULL,'18957524902',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225179803164581888','温子然','wenziran','wzr',NULL,0,'2024-12-13 22:05:09','6f99f199d70f4c89955d923c3d1e6b53','2024-12-13 22:05:09','0502832e40e4a0eb4c3cc3691ee66b6c',NULL,'18951710470',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225179803428823040','温止陌','wenzhimo','wzm',NULL,0,'2024-12-13 22:05:09','af21e970dce54f8e92f38d234faf4dbb','2024-12-13 22:05:09','74629a1b99412e9974142c18bf7c8af3',NULL,'18979476728',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225179803680481280','君澜殇','junlanshang','jls',NULL,0,'2024-12-13 22:05:09','2b553d08ecfa412a8e856830dd834a19','2024-12-13 22:05:09','38f5e59314b1015b2f80cd42acee90da',NULL,'18967207881',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225179803919556608','公冶胤画','gongyeyinhua','gyyh',NULL,0,'2024-12-13 22:05:09','8e1835cb102d4b4486c4d336a67771ac','2024-12-13 22:05:09','28718f33d5f3b14888025808cff134f8',NULL,'18984538949',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225179804154437632','冷孤烟','lengguyan','lgy',NULL,0,'2024-12-13 22:05:09','3c3425ae1e4b4d02a2f73a5506ae9572','2024-12-13 22:05:09','3d1c7ae745f6cc4f5611f63773713fbd',NULL,'18993723057',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225179804393512960','南宫夜','nangongye','ngy',NULL,0,'2024-12-13 22:05:09','53d780c17b6d4309b64eb33aa53145bb','2024-12-13 22:05:09','b64c0d8daf620df1ce7e5a2f440b328f',NULL,'18912511883',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225179804636782592','百里宸渊','bailichenyuan','blcy',NULL,0,'2024-12-13 22:05:09','3f764ee7a6e0462c8a5a1d830e435983','2024-12-13 22:05:09','7d195f524c5b462a66bb5fd7d4951979',NULL,'18924016361',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180619703222272','段博雅','duanboya','dby',NULL,0,'2024-12-13 22:08:23','420bc2340bd3419dbd9ea790bff636cc','2024-12-13 22:08:23','91fb3df71a9fc9820c9f5761a7f0734e',NULL,'18925200618',1,NULL,'1',0,0,0);
INSERT INTO `flyflow`.`flyflow_user` (`id`,`name_col`,`pinyin_col`,`py_col`,`avatar_url_col`,`del_flag`,`create_time`,`password_key_col`,`update_time`,`password_col`,`email_col`,`phone_col`,`status_col`,`parent_id_col`,`tenant_id`,`is_fs_account_col`,`is_dd_account_col`,`is_qw_account_col`) VALUES
                                                                                                                                                                                                                                                                                                        ('225180620181372928','陆淮宁','luhuaining','lhn',NULL,0,'2024-12-13 22:08:24','37ebc6c866c84ad7b9428951956d984b','2024-12-13 22:08:24','3f6889aba0fd8f433aae27037e32ed1e',NULL,'18980373140',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180620428836864','骆成言','luochengyan','lcy',NULL,0,'2024-12-13 22:08:24','f21e4e11cc54462baf1b0f175e13bc65','2024-12-13 22:08:24','ccfb95049f9a310a37421fe64c15700c',NULL,'18982647071',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180620680495104','晏不寐','yanbumei','ybm',NULL,0,'2024-12-13 22:08:24','7d41531ffb10449d9c1cab78fb85db1a','2024-12-13 22:08:24','718dd5e7135b81c8998c01f575520bf8',NULL,'18951837171',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180620940541952','唐贞翌','tangzhenyi','tzy',NULL,0,'2024-12-13 22:08:24','a2a6406dcc7b4f8bb2682dd4e41cdb24','2024-12-13 22:08:24','77f0a268047b7408b04458665b12ec0b',NULL,'18955022168',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180621200588800','程恨风','chenghenfeng','chf',NULL,0,'2024-12-13 22:08:24','0646d84691ed42a9980fd615f52d69ca','2024-12-13 22:08:24','1504adf98d83345ce517a1e8b7b8ef90',NULL,'18946013453',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180621456441344','苏瑾珏','sujinjue','sjj',NULL,0,'2024-12-13 22:08:24','995adf8ce9964274b8deedb5819bc598','2024-12-13 22:08:24','bfde5129a53c0995778fb3bab529786e',NULL,'18932083282',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180621703905280','顾潇然','guxiaoran','gxr',NULL,0,'2024-12-13 22:08:24','74cb31bb1f02493ab7c09e0379c8c25f','2024-12-13 22:08:24','ad2e41334d43e3d7581db8099acbf3ce',NULL,'18939792929',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180621955563520','柳云','liuyun','ly',NULL,0,'2024-12-13 22:08:24','50d6f319d8b0495e8be259940bfbf0f5','2024-12-13 22:08:24','68807207d5d5e7ee342705a7525e4c29',NULL,'18925359748',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180622228193280','宇文荒雪','yuwenhuangxue','ywhx',NULL,0,'2024-12-13 22:08:24','d5c87293db934b17bf7357e31a3bd8b6','2024-12-13 22:08:24','b1adc43f3c956cc93e09047af951cb88',NULL,'18980104276',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180622500823040','神傲冥','shenaoming','sam',NULL,0,'2024-12-13 22:08:24','572dcec11fe94431add9c6918fcf82f5','2024-12-13 22:08:24','d84f3df02458dee52fda5192825af714',NULL,'18915418174',1,NULL,'1',0,0,0);
INSERT INTO `flyflow`.`flyflow_user` (`id`,`name_col`,`pinyin_col`,`py_col`,`avatar_url_col`,`del_flag`,`create_time`,`password_key_col`,`update_time`,`password_col`,`email_col`,`phone_col`,`status_col`,`parent_id_col`,`tenant_id`,`is_fs_account_col`,`is_dd_account_col`,`is_qw_account_col`) VALUES
                                                                                                                                                                                                                                                                                                        ('225180622735704064','习羽皇','xiyuhuang','xyh',NULL,0,'2024-12-13 22:08:24','20fa6856ed55417ca8297541299339b8','2024-12-13 22:08:24','dc9930bf6f3d8f9bf3c72c7c709b2f24',NULL,'18969218391',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180622970585088','温子然','wenziran','wzr',NULL,0,'2024-12-13 22:08:24','4f689f100178415499fef4875b91764a','2024-12-13 22:08:24','8a4832afa2678e46def28ed23b58ca4e',NULL,'18954142024',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180623243214848','温止陌','wenzhimo','wzm',NULL,0,'2024-12-13 22:08:24','f6c4b3f19b9649b981c4ec58efddb419','2024-12-13 22:08:24','456d70013a870f6dfed6fd1e312004bd',NULL,'18934885365',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180623486484480','君澜殇','junlanshang','jls',NULL,0,'2024-12-13 22:08:24','27f830818d7141c48f140d0ca0ddf252','2024-12-13 22:08:24','1e66f0636f923c1cd20b71491c8d8f34',NULL,'18950764586',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180623717171200','公冶胤画','gongyeyinhua','gyyh',NULL,0,'2024-12-13 22:08:24','61adcea5ff1140c1886dbf3f9b95e1e2','2024-12-13 22:08:24','dd4711a18bb318acf9213a060db926ab',NULL,'18912822326',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180623952052224','冷孤烟','lengguyan','lgy',NULL,0,'2024-12-13 22:08:24','9ba107b286944eb298608e5c01735c18','2024-12-13 22:08:24','b530b924c77eaabed9b91dc3fa061d3c',NULL,'18974705792',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180624220487680','南宫夜','nangongye','ngy',NULL,0,'2024-12-13 22:08:24','7b5c2ed06ad24831a3343b73c33e2b99','2024-12-13 22:08:24','5b9f0e47df69a68559cd5f42e7d13593',NULL,'18970767241',1,NULL,'1',0,0,0),
                                                                                                                                                                                                                                                                                                        ('225180624463757312','百里宸渊','bailichenyuan','blcy',NULL,0,'2024-12-13 22:08:25','82b0b1c1c5d74eee89400b4f1014a4f5','2024-12-13 22:08:25','7e1fcc15466ef234566c2edaa13d9dfc',NULL,'18993033579',1,NULL,'1',0,0,0);INSERT INTO `flyflow`.`flyflow_user_role` (`id`,`del_flag`,`create_time`,`update_time`,`user_id_col`,`role_id_col`,`tenant_id`) VALUES
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179800111128576',0,'2024-12-13 22:05:08','2024-12-13 22:05:08','225179799905607680','ROOT','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179800371175424',0,'2024-12-13 22:05:08','2024-12-13 22:05:08','225179800341815296','ROOT','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179800627027968',0,'2024-12-13 22:05:08','2024-12-13 22:05:08','225179800597667840','ROOT','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179800878686208',0,'2024-12-13 22:05:08','2024-12-13 22:05:08','225179800845131776','ROOT','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179801121955840',0,'2024-12-13 22:05:08','2024-12-13 22:05:08','225179801092595712','ROOT','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179801377808384',0,'2024-12-13 22:05:08','2024-12-13 22:05:08','225179801344253952','ROOT','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179801633660928',0,'2024-12-13 22:05:08','2024-12-13 22:05:08','225179801604300800','ROOT','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179801897902080',0,'2024-12-13 22:05:08','2024-12-13 22:05:08','225179801864347648','ROOT','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179802170531840',0,'2024-12-13 22:05:08','2024-12-13 22:05:08','225179802136977408','ROOT','1'),
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  ('225179802455744512',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179802422190080','ROOT','1');
INSERT INTO `flyflow`.`flyflow_user_role` (`id`,`del_flag`,`create_time`,`update_time`,`user_id_col`,`role_id_col`,`tenant_id`) VALUES
                                                                                                                                    ('225179802711597056',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179802673848320','ROOT','1'),
                                                                                                                                    ('225179802954866688',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179802921312256','ROOT','1'),
                                                                                                                                    ('225179803198136320',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179803164581888','ROOT','1'),
                                                                                                                                    ('225179803458183168',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179803428823040','ROOT','1'),
                                                                                                                                    ('225179803714035712',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179803680481280','ROOT','1'),
                                                                                                                                    ('225179803944722432',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179803919556608','ROOT','1'),
                                                                                                                                    ('225179804179603456',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179804154437632','ROOT','1'),
                                                                                                                                    ('225179804427067392',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179804393512960','ROOT','1'),
                                                                                                                                    ('225179804661948416',0,'2024-12-13 22:05:09','2024-12-13 22:05:09','225179804636782592','ROOT','1'),
                                                                                                                                    ('225180619946491904',0,'2024-12-13 22:08:23','2024-12-13 22:08:23','225180619703222272','ROOT','1');
INSERT INTO `flyflow`.`flyflow_user_role` (`id`,`del_flag`,`create_time`,`update_time`,`user_id_col`,`role_id_col`,`tenant_id`) VALUES
                                                                                                                                    ('225180620210733056',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180620181372928','ROOT','1'),
                                                                                                                                    ('225180620462391296',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180620428836864','ROOT','1'),
                                                                                                                                    ('225180620714049536',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180620680495104','ROOT','1'),
                                                                                                                                    ('225180620974096384',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180620940541952','ROOT','1'),
                                                                                                                                    ('225180621229948928',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180621200588800','ROOT','1'),
                                                                                                                                    ('225180621485801472',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180621456441344','ROOT','1'),
                                                                                                                                    ('225180621733265408',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180621703905280','ROOT','1'),
                                                                                                                                    ('225180621989117952',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180621955563520','ROOT','1'),
                                                                                                                                    ('225180622265942016',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180622228193280','ROOT','1'),
                                                                                                                                    ('225180622530183168',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180622500823040','ROOT','1');
INSERT INTO `flyflow`.`flyflow_user_role` (`id`,`del_flag`,`create_time`,`update_time`,`user_id_col`,`role_id_col`,`tenant_id`) VALUES
                                                                                                                                    ('225180622765064192',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180622735704064','ROOT','1'),
                                                                                                                                    ('225180623004139520',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180622970585088','ROOT','1'),
                                                                                                                                    ('225180623280963584',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180623243214848','ROOT','1'),
                                                                                                                                    ('225180623515844608',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180623486484480','ROOT','1'),
                                                                                                                                    ('225180623746531328',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180623717171200','ROOT','1'),
                                                                                                                                    ('225180623981412352',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180623952052224','ROOT','1'),
                                                                                                                                    ('225180624249847808',0,'2024-12-13 22:08:24','2024-12-13 22:08:24','225180624220487680','ROOT','1'),
                                                                                                                                    ('225180624488923136',0,'2024-12-13 22:08:25','2024-12-13 22:08:25','225180624463757312','ROOT','1');INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                                                                                                                                                                                                                                                                       ('259905708105293824',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-01-01',2,'1'),
                                                                                                                                                                                                                                                                                                                                                                       ('259905708180791296',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-01-26',1,'1'),
                                                                                                                                                                                                                                                                                                                                                                       ('259905708214345728',1,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-01-27',2,'1'),
                                                                                                                                                                                                                                                                                                                                                                       ('259905708243705856',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-01-28',2,'1'),
                                                                                                                                                                                                                                                                                                                                                                       ('259905708268871680',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-01-29',2,'1'),
                                                                                                                                                                                                                                                                                                                                                                       ('259905708289843200',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-01-30',2,'1'),
                                                                                                                                                                                                                                                                                                                                                                       ('259905708323397632',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-01-31',2,'1'),
                                                                                                                                                                                                                                                                                                                                                                       ('259905708344369152',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-02-03',2,'1'),
                                                                                                                                                                                                                                                                                                                                                                       ('259905708365340672',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-02-04',2,'1'),
                                                                                                                                                                                                                                                                                                                                                                       ('259905708386312192',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-02-08',1,'1');
INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                              ('259905708419866624',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-04-04',2,'1'),
                                                                                                                              ('259905708453421056',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-04-27',1,'1'),
                                                                                                                              ('259905708478586880',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-05-01',2,'1'),
                                                                                                                              ('259905708507947008',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-05-02',2,'1'),
                                                                                                                              ('259905708537307136',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-05-05',2,'1'),
                                                                                                                              ('259905708579250176',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-06-02',2,'1'),
                                                                                                                              ('259905708621193216',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-09-28',1,'1'),
                                                                                                                              ('259905708650553344',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-10-01',2,'1'),
                                                                                                                              ('259905708679913472',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-10-02',2,'1'),
                                                                                                                              ('259905708700884992',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-10-03',2,'1');
INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                              ('259905708721856512',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-10-06',2,'1'),
                                                                                                                              ('259905708742828032',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-10-07',2,'1'),
                                                                                                                              ('259905708767993856',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-10-08',2,'1'),
                                                                                                                              ('259905708788965376',0,'2025-03-19 17:53:30','2025-03-19 17:53:30','2025-10-11',1,'1'),
                                                                                                                              ('348758122596761600',0,'2025-11-19 22:21:16','2025-11-19 22:21:16','2026-01-01',2,'1'),
                                                                                                                              ('348758179639296000',0,'2025-11-19 22:21:30','2025-11-19 22:21:30','2026-01-02',2,'1'),
                                                                                                                              ('348758279354679296',0,'2025-11-19 22:21:53','2025-11-19 22:21:53','2026-01-04',1,'1'),
                                                                                                                              ('348758279354679297',0,'2025-11-19 22:23:40','2025-11-19 22:23:40','2026-02-14',1,'1'),
                                                                                                                              ('348758279354679298',0,'2025-11-19 22:25:50','2025-11-19 22:25:50','2026-02-16',2,'1'),
                                                                                                                              ('348758279354679299',0,'2025-11-19 22:25:50','2025-11-19 22:25:50','2026-02-17',2,'1');
INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                              ('348758279354679300',0,'2025-11-19 22:25:50','2025-11-19 22:25:50','2026-02-18',2,'1'),
                                                                                                                              ('348758279354679301',0,'2025-11-19 22:25:50','2025-11-19 22:25:50','2026-02-19',2,'1'),
                                                                                                                              ('348758279354679302',0,'2025-11-19 22:25:50','2025-11-19 22:25:50','2026-02-20',2,'1'),
                                                                                                                              ('348758279354679303',0,'2025-11-19 22:25:50','2025-11-19 22:25:50','2026-02-23',2,'1'),
                                                                                                                              ('348758279354679304',0,'2025-11-19 22:26:30','2025-11-19 22:26:30','2026-02-28',1,'1'),
                                                                                                                              ('348758279354679305',0,'2025-11-19 22:27:14','2025-11-19 22:27:14','2026-04-06',2,'1'),
                                                                                                                              ('348758279354679306',0,'2025-11-19 22:28:27','2025-11-19 22:28:27','2026-05-01',2,'1'),
                                                                                                                              ('348758279354679307',0,'2025-11-19 22:28:27','2025-11-19 22:28:27','2026-05-04',2,'1'),
                                                                                                                              ('348758279354679308',0,'2025-11-19 22:28:27','2025-11-19 22:28:27','2026-05-05',2,'1'),
                                                                                                                              ('348758279354679309',0,'2025-11-19 22:28:27','2025-11-19 22:28:27','2026-05-09',1,'1');
INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                              ('348758279354679310',0,'2025-11-19 22:29:35','2025-11-19 22:29:35','2026-06-19',2,'1'),
                                                                                                                              ('348758279354679311',0,'2025-11-19 22:30:04','2025-11-19 22:30:04','2026-09-20',1,'1'),
                                                                                                                              ('348758279354679312',0,'2025-11-19 22:30:32','2025-11-19 22:30:32','2026-09-25',2,'1'),
                                                                                                                              ('348758279354679313',0,'2025-11-19 22:31:47','2025-11-19 22:31:47','2026-10-01',2,'1'),
                                                                                                                              ('348758279354679314',0,'2025-11-19 22:31:47','2025-11-19 22:31:47','2026-10-02',2,'1'),
                                                                                                                              ('348758279354679315',0,'2025-11-19 22:31:47','2025-11-19 22:31:47','2026-10-05',2,'1'),
                                                                                                                              ('348758279354679316',0,'2025-11-19 22:31:47','2025-11-19 22:31:47','2026-10-06',2,'1'),
                                                                                                                              ('348758279354679317',0,'2025-11-19 22:31:47','2025-11-19 22:31:47','2026-10-07',2,'1'),
                                                                                                                              ('348758279354679318',0,'2025-11-19 22:32:08','2025-11-19 22:32:08','2026-10-10',1,'1'),
                                                                                                                              ('349470433783341056',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-01-01',2,'default');
INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                              ('349470433833672704',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-01-26',1,'default'),
                                                                                                                              ('349470433846255616',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-01-28',2,'default'),
                                                                                                                              ('349470433858838528',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-01-29',2,'default'),
                                                                                                                              ('349470433871421440',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-01-30',2,'default'),
                                                                                                                              ('349470433879810048',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-01-31',2,'default'),
                                                                                                                              ('349470433896587264',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-02-03',2,'default'),
                                                                                                                              ('349470433904975872',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-02-04',2,'default'),
                                                                                                                              ('349470433909170176',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-02-08',1,'default'),
                                                                                                                              ('349470433913364480',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-04-04',2,'default'),
                                                                                                                              ('349470433930141696',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-04-27',1,'default');
INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                              ('349470433938530304',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-05-01',2,'default'),
                                                                                                                              ('349470433946918912',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-05-02',2,'default'),
                                                                                                                              ('349470433951113216',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-05-05',2,'default'),
                                                                                                                              ('349470433963696128',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-06-02',2,'default'),
                                                                                                                              ('349470433972084736',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-09-28',1,'default'),
                                                                                                                              ('349470433984667648',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-10-01',2,'default'),
                                                                                                                              ('349470433993056256',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-10-02',2,'default'),
                                                                                                                              ('349470434001444864',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-10-03',2,'default'),
                                                                                                                              ('349470434009833472',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-10-06',2,'default'),
                                                                                                                              ('349470434018222080',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-10-07',2,'default');
INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                              ('349470434026610688',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-10-08',2,'default'),
                                                                                                                              ('349470434034999296',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2025-10-11',1,'default'),
                                                                                                                              ('349470434039193600',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-01-01',2,'default'),
                                                                                                                              ('349470434051776512',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-01-02',2,'default'),
                                                                                                                              ('349470434060165120',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-01-04',1,'default'),
                                                                                                                              ('349470434068553728',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-02-14',1,'default'),
                                                                                                                              ('349470434076942336',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-02-16',2,'default'),
                                                                                                                              ('349470434085330944',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-02-17',2,'default'),
                                                                                                                              ('349470434097913856',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-02-18',2,'default'),
                                                                                                                              ('349470434106302464',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-02-19',2,'default');
INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                              ('349470434114691072',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-02-20',2,'default'),
                                                                                                                              ('349470434123079680',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-02-23',2,'default'),
                                                                                                                              ('349470434135662592',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-02-28',1,'default'),
                                                                                                                              ('349470434144051200',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-04-06',2,'default'),
                                                                                                                              ('349470434148245504',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-05-01',2,'default'),
                                                                                                                              ('349470434160828416',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-05-04',2,'default'),
                                                                                                                              ('349470434165022720',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-05-05',2,'default'),
                                                                                                                              ('349470434173411328',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-05-09',1,'default'),
                                                                                                                              ('349470434181799936',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-06-19',2,'default'),
                                                                                                                              ('349470434194382848',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-09-20',1,'default');
INSERT INTO `flyflow`.`flyflow_work_date` (`id`,`del_flag`,`create_time`,`update_time`,`date_col`,`type_col`,`tenant_id`) VALUES
                                                                                                                              ('349470434206965760',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-09-25',2,'default'),
                                                                                                                              ('349470434215354368',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-10-01',2,'default'),
                                                                                                                              ('349470434223742976',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-10-02',2,'default'),
                                                                                                                              ('349470434232131584',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-10-05',2,'default'),
                                                                                                                              ('349470434244714496',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-10-06',2,'default'),
                                                                                                                              ('349470434253103104',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-10-07',2,'default'),
                                                                                                                              ('349470434261491712',0,'2025-11-21 21:31:44','2025-11-21 21:31:44','2026-10-10',1,'default');