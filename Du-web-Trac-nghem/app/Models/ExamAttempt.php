<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class ExamAttempt extends Model
{
    use HasFactory;

    const STATUS_IN_PROGRESS = 'in_progress';
    const STATUS_SUBMITTED = 'submitted';
    const STATUS_AUTO_SUBMITTED = 'auto_submitted';
    const STATUS_GRADED = 'graded';

    protected $fillable = [
        'exam_id',
        'exam_session_id',
        'exam_room_id',
        'student_id',
        'started_at',
        'completed_at',
        'total_score',
        'cheat_count',
        'is_published',
        'client_ip',
        'status',
    ];

    protected $casts = [
        'is_published' => 'boolean',
        'started_at' => 'datetime',
        'completed_at' => 'datetime',
    ];

    public function exam()
    {
        return $this->belongsTo(Exam::class);
    }

    public function session()
    {
        return $this->belongsTo(ExamSession::class, 'exam_session_id');
    }

    public function room()
    {
        return $this->belongsTo(ExamRoom::class, 'exam_room_id');
    }

    public function studentAnswers()
    {
        return $this->hasMany(StudentAnswer::class);
    }

    public function student()
    {
        return $this->belongsTo(User::class, 'student_id');
    }

    public function regradeRequest()
    {
        return $this->hasOne(RegradeRequest::class);
    }

    public function isScorePublished(): bool
    {
        // Kiểm tra xem bài thi này hoặc ca thi liên kết đã được công bố điểm chưa
        if ($this->is_published) {
            return true;
        }
        if ($this->session && $this->session->is_scores_published) {
            return true;
        }
        return false;
    }
}
