<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Exam extends Model
{
    use HasFactory;

    const STATUS_DRAFT = 'DRAFT';
    const STATUS_SUBMITTED = 'SUBMITTED';
    const STATUS_REVIEWING = 'REVIEWING';
    const STATUS_NEED_REVISION = 'NEED_REVISION';
    const STATUS_APPROVED = 'APPROVED';
    const STATUS_REJECTED = 'REJECTED';

    protected $fillable = [
        'title',
        'code',
        'subject_id',
        'duration_minutes',
        'start_time',
        'end_time',
        'attempts_allowed',
        'review_config',
        'created_by',
        'status',
        'review_feedback',
        'total_points',
        'is_practice',
        'version',
        'submitted_at',
        'approved_at',
        'approved_by',
    ];

    public function approver()
    {
        return $this->belongsTo(User::class, 'approved_by');
    }

    public function subject()
    {
        return $this->belongsTo(Subject::class);
    }

    public function questions()
    {
        return $this->belongsToMany(Question::class, 'exam_questions', 'exam_id', 'question_id')
                    ->withPivot('order_index');
    }

    public function creator()
    {
        return $this->belongsTo(User::class, 'created_by');
    }

    public function sessions()
    {
        return $this->hasMany(ExamSession::class);
    }

    public function attempts()
    {
        return $this->hasMany(ExamAttempt::class);
    }

    public function isApproved(): bool
    {
        return $this->status === self::STATUS_APPROVED;
    }

    public function isDraft(): bool
    {
        return $this->status === self::STATUS_DRAFT;
    }

    public function isNeedRevision(): bool
    {
        return $this->status === self::STATUS_NEED_REVISION;
    }

    public function getStatusLabelAttribute(): string
    {
        return match($this->status) {
            self::STATUS_DRAFT => 'Bản nháp',
            self::STATUS_SUBMITTED => 'Đã gửi duyệt',
            self::STATUS_REVIEWING => 'Đang kiểm tra',
            self::STATUS_NEED_REVISION => 'Yêu cầu chỉnh sửa',
            self::STATUS_APPROVED => 'Đã duyệt',
            self::STATUS_REJECTED => 'Từ chối',
            default => $this->status ?? 'Bản nháp'
        };
    }
}
