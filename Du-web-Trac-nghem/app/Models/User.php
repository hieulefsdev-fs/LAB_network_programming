<?php

namespace App\Models;

// use Illuminate\Contracts\Auth\MustVerifyEmail;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Foundation\Auth\User as Authenticatable;
use Illuminate\Notifications\Notifiable;
use Laravel\Sanctum\HasApiTokens;

class User extends Authenticatable
{
    use HasApiTokens, HasFactory, Notifiable;

    const ROLE_ADMIN = 'admin';
    const ROLE_TEACHER = 'teacher';
    const ROLE_MANAGER = 'manager';
    const ROLE_EXAMINATION = 'examination';
    const ROLE_FACULTY = 'faculty';
    const ROLE_INVIGILATOR = 'invigilator';
    const ROLE_STUDENT = 'student';
    const ROLE_TRAINING = 'training';

    /**
     * The attributes that are mass assignable.
     *
     * @var array<int, string>
     */
    protected $fillable = [
        'name',
        'code',
        'email',
        'password',
        'role',
        'status',
        'faculty_id',
        'phone',
    ];

    /**
     * The attributes that should be hidden for serialization.
     *
     * @var array<int, string>
     */
    protected $hidden = [
        'password',
        'remember_token',
    ];

    /**
     * The attributes that should be cast.
     *
     * @var array<string, string>
     */
    protected $casts = [
        'email_verified_at' => 'datetime',
    ];

    public function faculty()
    {
        return $this->belongsTo(Faculty::class);
    }

    public function examCandidates()
    {
        return $this->hasMany(ExamCandidate::class, 'student_id');
    }

    public function invigilatorAssignments()
    {
        return $this->hasMany(InvigilatorAssignment::class, 'user_id');
    }

    public function notifications()
    {
        return $this->hasMany(Notification::class, 'user_id');
    }

    /**
     * Check if user has a specific role.
     *
     * @param string|array $role
     * @return bool
     */
    public function hasRole($role)
    {
        if (is_array($role)) {
            return in_array($this->role, $role);
        }
        return $this->role === $role;
    }

    public function isAdmin() { return $this->role === self::ROLE_ADMIN; }
    public function isTeacher() { return $this->role === self::ROLE_TEACHER; }
    public function isManager() { return $this->role === self::ROLE_MANAGER; }
    public function isExamination() { return $this->role === self::ROLE_EXAMINATION; }
    public function isFaculty() { return $this->role === self::ROLE_FACULTY; }
    public function isInvigilator() { return $this->role === self::ROLE_INVIGILATOR; }
    public function isStudent() { return $this->role === self::ROLE_STUDENT; }
    public function isTraining() { return $this->role === self::ROLE_TRAINING; }

    public function getRoleNameAttribute()
    {
        return match($this->role) {
            self::ROLE_ADMIN => 'Admin hệ thống',
            self::ROLE_TEACHER => 'Giảng viên',
            self::ROLE_MANAGER => 'Phòng Quản lý',
            self::ROLE_EXAMINATION => 'Phòng Khảo thí',
            self::ROLE_FACULTY => 'Khoa',
            self::ROLE_INVIGILATOR => 'Giám sát thi',
            self::ROLE_STUDENT => 'Sinh viên',
            self::ROLE_TRAINING => 'Phòng Đào tạo',
            default => 'Chưa phân quyền'
        };
    }

    public function getDashboardRouteAttribute()
    {
        return match($this->role) {
            self::ROLE_ADMIN => 'admin.dashboard',
            self::ROLE_TEACHER => 'teacher.dashboard',
            self::ROLE_MANAGER => 'manager.dashboard',
            self::ROLE_EXAMINATION => 'examination.dashboard',
            self::ROLE_FACULTY => 'faculty.dashboard',
            self::ROLE_INVIGILATOR => 'invigilator.dashboard',
            self::ROLE_STUDENT => 'student.dashboard',
            self::ROLE_TRAINING => 'training.dashboard',
            default => 'dashboard'
        };
    }
}
