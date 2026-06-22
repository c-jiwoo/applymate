# 관리자 채용공고 보관 및 외부 동기화 정책

## 기본 원칙

- 관리자 공고 삭제는 실제 데이터 삭제가 아닌 보관(soft delete)으로 처리한다.
- `jobs`에는 보관 당시 공고 내용과 AI 정리 결과를 유지한다.
- 보관된 외부 공고가 배치에서 다시 발견되어도 자동 복구하거나 덮어쓰지 않는다.
- 보관 이후 외부 데이터 변경은 `job_sync_changes`에 스냅샷 이력으로 저장한다.
- 같은 외부 스냅샷이 반복 수집되면 중복 이력을 생성하지 않는다.

## 배치 처리

```text
신규 공고
→ jobs 등록

활성 공고
→ jobs 최신화
→ 검수 원문 변경 시 AI 결과 무효화 및 PENDING 전환

보관 공고
→ jobs 유지
→ 마지막 외부 변경 스냅샷과 비교
→ 변경된 경우 job_sync_changes 저장
→ 변경되지 않은 경우 SKIP
```

## 관리자 API

| 기능 | Method | URL |
|---|---|---|
| 활성 공고 조회 | GET | `/admin/jobs?archived=false` |
| 보관 공고 조회 | GET | `/admin/jobs?archived=true` |
| 공고 보관 | DELETE | `/admin/jobs/{jobId}?deletionReason=사유` |
| 외부 변경 이력 조회 | GET | `/admin/jobs/{jobId}/sync-changes` |
| 공고 복구 | PATCH | `/admin/jobs/{jobId}/restore` |
| AI 일괄 분석 | POST | `/admin/jobs/ai-results/batch?limit=20` |

최신 외부 데이터를 적용하여 복구:

```json
{
  "applyLatestExternalData": true
}
```

삭제 당시 내용으로 복구:

```json
{
  "applyLatestExternalData": false
}
```

복구된 공고는 항상 `PENDING` 상태가 된다. 최신 외부 데이터 적용으로 지원자격,
우대사항 또는 전형절차가 변경되면 기존 AI 결과를 무효화하고
`aiStatus`를 `NOT_STARTED`로 변경한다.

## AI 분석 및 승인

- 일괄 분석 대상은 `PENDING`이면서 `NOT_STARTED` 또는 `FAILED`인 활성 공고다.
- 한 공고의 분석 실패는 다른 공고의 처리를 중단하지 않는다.
- `APPROVED` 처리는 `aiStatus = COMPLETED`이고 `job_ai_results` 레코드가 있을 때만 가능하다.
- 원문에서 추출할 내용이 없어 결과 필드가 비어 있더라도, 분석 완료 레코드가 존재하면 승인할 수 있다.
