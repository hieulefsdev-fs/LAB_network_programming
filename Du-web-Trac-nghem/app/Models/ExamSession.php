<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class ExamSession extends Model
{
    use HasFactory;

    const STATUS_SCHEDULED = 'SCHEDULED';
    const STATUS_OPEN = 'OPEN';
    const STATUS_IN_PROGRESS = 'IN_PROGRESS';
    const STATUS_FINISHED = 'FINISHED';
    const STATUS_CANCELLED = 'CANCELLED';

    protected $fillable = [
        'examination_period_id',
        'subject_id',
        'exam_id',
        'title',
        'session_date',
        'start_time',
        'end_time',
        'duration_minutes',
        'status',
        'is_scores_published',
        'published_at',
        'created_by',
    ];

    protected $casts = [
        'is_scores_published' => 'boolean',
        'session_date' => 'date',
        'published_at' => 'datetime',
    ];

    public function period()
    {
        return $this->belongsTo(ExaminationPeriod::class, 'examination_period_id');
    }

    public function subject()
    {
        return $this->belongsTo(Subject::class);
    }

    public function exam()
    {
        return $this->belongsTo(Exam::class, 'exam_id');
    }

    public function rooms()
    {
        return $this->belongsToMany(ExamRoom::class, 'exam_session_rooms', 'exam_session_id', 'exam_room_id')
                    ->withPivot('capacity');
    }

    public function candidates()
    {
        return $this->hasMany(ExamCandidate::class);
    }

    public function attempts()
    {
        return $this->hasMany(ExamAttempt::class);
    }

    public function invigilatorAssignments()
    {
        return $this->hasMany(InvigilatorAssignment::class);
    }

    public function incidents()
    {
        return $this->hasMany(ExamIncident::class);
    }

    public function violations()
    {
        return $this->hasMany(ExamViolation::class);
    }

    public function creator()
    {
        return $this->belongsTo(User::class, 'created_by');
    }

    public function isOpenForExam()
    {
        return in_array($this->status, [self::STATUS_OPEN, self::STATUS_IN_PROGRESS]);
    }
}
