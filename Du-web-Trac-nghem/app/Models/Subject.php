<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Subject extends Model
{
    use HasFactory;

    protected $fillable = ['code', 'name', 'major_id', 'credits', 'description'];

    public function major()
    {
        return $this->belongsTo(Major::class);
    }
}
