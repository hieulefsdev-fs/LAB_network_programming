<?php

namespace App\Services;

use App\Models\ActivityLog;
use Illuminate\Support\Facades\Auth;

class ActivityLogger
{
    public static function log(string $action, $entity = null, string $description = '', array $details = null)
    {
        try {
            $userId = Auth::id();
            $entityType = null;
            $entityId = null;

            if (is_object($entity)) {
                $entityType = class_basename($entity);
                $entityId = $entity->id ?? null;
            } elseif (is_string($entity)) {
                $entityType = $entity;
            }

            ActivityLog::create([
                'user_id' => $userId,
                'action' => $action,
                'entity_type' => $entityType,
                'entity_id' => $entityId,
                'description' => $description,
                'ip_address' => request()->ip(),
                'details' => $details,
            ]);
        } catch (\Throwable $e) {
            \Log::error('ActivityLogger failed: ' . $e->getMessage());
        }
    }
}
