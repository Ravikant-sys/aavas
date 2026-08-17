from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import List
import trimesh
import numpy as np
import io
from fastapi.responses import StreamingResponse

app = FastAPI(title="Archura3D Python Mesh Service")

class RoomSchema(BaseModel):
    id: str
    type: str
    x: float
    z: float
    w: float
    h: float

class LayoutRequest(BaseModel):
    plotWidth: float
    plotLength: float
    rooms: List[RoomSchema]

@app.get("/health")
def health_check():
    return {"status": "UP", "service": "python-mesh-service"}

@app.post("/api/mesh/generate")
def generate_mesh(layout: LayoutRequest):
    """
    Procedurally extrudes 2D coordinate layouts into physical 3D walls and floor plates,
    returning a valid binary .glb file for immediate browser WebGL rendering.
    """
    try:
        # Create an empty 3D scene
        scene = trimesh.Scene()
        
        # Build 3D Slab Foundation (Floor Plate)
        # Bounding boxes in trimesh are centered, so we translate the offsets
        floor_mesh = trimesh.creation.box(extents=[layout.plotWidth, 0.1, layout.plotLength])
        floor_mesh.visual.face_colors = [220, 220, 220, 255] # Light grey structural concrete color
        floor_mesh.apply_translation([layout.plotWidth / 2, -0.05, layout.plotLength / 2])
        scene.add_geometry(floor_mesh)

        # Extrude walls for each room boundary
        for room in layout.rooms:
            rx = room.x + room.w / 2
            rz = room.z + room.h / 2
            
            wall_height = 9.0  # Standard ceiling clearance height (feet)
            wall_thickness = 0.5  # Standard brick/stud wall thickness (feet)
            
            # 1. North Wall Segment
            n_wall = trimesh.creation.box(extents=[room.w, wall_height, wall_thickness])
            n_wall.visual.face_colors = [240, 240, 240, 255]
            n_wall.apply_translation([rx, wall_height / 2, room.z])
            scene.add_geometry(n_wall)
            
            # 2. South Wall Segment
            s_wall = trimesh.creation.box(extents=[room.w, wall_height, wall_thickness])
            s_wall.visual.face_colors = [240, 240, 240, 255]
            s_wall.apply_translation([rx, wall_height / 2, room.z + room.h])
            scene.add_geometry(s_wall)
            
            # 3. West Wall Segment
            w_wall = trimesh.creation.box(extents=[wall_thickness, wall_height, room.h])
            w_wall.visual.face_colors = [230, 230, 230, 255]
            w_wall.apply_translation([room.x, wall_height / 2, rz])
            scene.add_geometry(w_wall)
            
            # 4. East Wall Segment
            e_wall = trimesh.creation.box(extents=[wall_thickness, wall_height, room.h])
            e_wall.visual.face_colors = [230, 230, 230, 255]
            e_wall.apply_translation([room.x + room.w, wall_height / 2, rz])
            scene.add_geometry(e_wall)

        # Export completed scene to raw binary glTF/glb bytes
        glb_data = scene.export(file_type="glb")
        
        # Stream the binary data back with appropriate content headers
        return StreamingResponse(
            io.BytesIO(glb_data), 
            media_type="model/gltf-binary", 
            headers={"Content-Disposition": "attachment; filename=layout.glb"}
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
