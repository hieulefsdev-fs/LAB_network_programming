<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class ExamCandidate extends Model
{
    use HasFactory;

    const CHECKIN_NOT = 'not_checked_in';
    const CHECKIN_OK = 'checked_in';
    const CHECKIN_ABSENT = 'absent';
    const CHECKIN_DISQUALIFIED = 'disqualified';

    protected $fillable = [
        'exam_session_id',
        'exam_room_id',
        'student_id',
        'seat_number',
        'check_in_status',
        'check_in_at',
        'notes',
    ];

    protected $casts = [
        'check_in_at' => 'datetime',
    ];

    public function session()
    {
        return $this->belongsTo(ExamSession::class, 'exam_session_id');
    }

    public function room()
    {
        return $this->belongsTo(ExamRoom::class, 'exam_room_id');
    }

    public function student()
    {
        return $this->belongsTo(User::class, 'student_id');
    }

    public function getCheckInLabelAttribute()
    {
        return match($this->check_in_status) {
            self::CHECKIN_NOT => 'Chưa xác nhận',
            self::CHECKIN_OK => 'Đã xác nhận',
            self::CHECKIN_ABSENT => 'Vắng thi',
            self::CHECKIN_DISQUALIFIED => 'Không đủ điều kiện',
            default => 'Chưa xác nhận'
        };
    }
}
