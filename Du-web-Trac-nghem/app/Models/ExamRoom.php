<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class ExamRoom extends Model
{
    use HasFactory;

    protected $fillable = [
        'code',
        'name',
        'capacity',
        'location',
        'status',
    ];

    public function sessionRooms()
    {
        return $this->hasMany(ExamSessionRoom::class);
    }

    public function candidates()
    {
        return $this->hasMany(ExamCandidate::class);
    }
}
