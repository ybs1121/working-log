# WorkLog 플로우 차트

```mermaid
flowchart TD
    Client([클라이언트]) -->|HTTP 요청| C1

    subgraph Controller["WorkLogController"]
        C1["POST /worklogs — 생성"]
        C2["GET /worklogs/{id} — 단건 조회"]
        C3["GET /worklogs — 목록 조회"]
        C4["PUT /worklogs/{id} — 수정"]
        C5["DELETE /worklogs/{id} — 삭제"]
    end

    subgraph Service["WorkLogService"]
        subgraph CREATE["createWorkLog @Transactional"]
            S1[사용자 활성 검증] --> S2[프로젝트 ACTIVE 검증]
            S2 --> S3[WorkLog.create 엔티티 생성]
            S3 --> S4[repository.save]
        end

        subgraph READ_ONE["getWorkLog @Transactional readOnly"]
            S5[workLogId로 조회]
        end

        subgraph READ_ALL["getWorkLogs @Transactional readOnly"]
            S6["전체 조회 workDate DESC, workLogId DESC"]
        end

        subgraph UPDATE["updateWorkLog @Transactional"]
            S7[workLogId로 조회] --> S8[사용자 활성 검증]
            S8 --> S9[프로젝트 ACTIVE 검증]
            S9 --> S10[WorkLog.update 필드 업데이트]
            S10 --> S11[Dirty Checking 자동 저장]
        end

        subgraph DEL["deleteWorkLog @Transactional"]
            S12[workLogId로 조회] --> S13[Hard Delete]
        end
    end

    subgraph Errors["예외 처리 BizException"]
        E1["USR00002 — 비활성/미존재 사용자"]
        E2["WRK00002 — 쓰기 불가 프로젝트 WAITING/ENDED/삭제됨"]
        E3["WRK00001 — 업무일지 미존재"]
    end

    subgraph DB["Database"]
        DB1[(WorkLog)]
        DB2[(User)]
        DB3[(Project)]
    end

    C1 --> S1
    C2 --> S5
    C3 --> S6
    C4 --> S7
    C5 --> S12

    S1 --> DB2
    S1 -->|실패| E1
    S2 --> DB3
    S2 -->|실패| E2
    S4 --> DB1

    S5 --> DB1
    S5 -->|미존재| E3

    S6 --> DB1

    S7 --> DB1
    S7 -->|미존재| E3
    S8 --> DB2
    S8 -->|실패| E1
    S9 --> DB3
    S9 -->|실패| E2
    S11 --> DB1

    S12 --> DB1
    S12 -->|미존재| E3
    S13 --> DB1

    S4 --> R1[WorkLogResponse]
    S5 --> R1
    S6 --> R2["List of WorkLogResponse"]
    S11 --> R1
    S13 --> R3[Void]

    R1 -->|ApiResponse| Client
    R2 -->|ApiResponse| Client
    R3 -->|ApiResponse| Client
```