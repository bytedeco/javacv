package org.bytedeco.javacv;

import java.io.File;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ProjectiveDeviceTest {

    // Base ProjectiveDevice should return null for its group name
    // because only the subclasses get individually reported in the
    // serialization method (write())
    @Test
    public void testBaseProjectiveDeviceHasNullGroupName() {
        ProjectiveDevice device = new ProjectiveDevice("base_device");
        assertNull(device.getDeviceGroupName());
    }

    // CameraDevice should report itself as under the "Cameras" group
    @Test
    public void testCameraDeviceReturnsCamerasGroupName() {
        CameraDevice camera = new CameraDevice("camera_device");
        assertEquals("Cameras", camera.getDeviceGroupName());
    }

    // ProjectorDevice should report itself as under the "Projectors" group
    @Test
    public void testProjectorDeviceReturnsProjectorsGroupName() {
        ProjectorDevice projector = new ProjectorDevice("projector_device");
        assertEquals("Projectors", projector.getDeviceGroupName());
    }

    // Writing mixed devices should group them into Cameras and Projectors sections and read back cleanly
    @Test
    public void testWriteGroupsDevicesPolymorphically() throws Exception {
        // Create a different camera and projector to be serialized together in a temp file
        File tempFile = File.createTempFile("temp", ".txt");
        tempFile.deleteOnExit();

        CameraDevice camera = new CameraDevice("camera_device");
        camera.imageWidth = 640;
        camera.imageHeight = 480;

        ProjectorDevice projector = new ProjectorDevice("projector_device");
        projector.imageWidth = 1280;
        projector.imageHeight = 720;

        // Serialize
        ProjectiveDevice.write(tempFile.getAbsolutePath(), camera, projector);

        // Deserialize each
        CameraDevice[] readCameras = CameraDevice.read(tempFile.getAbsolutePath());
        ProjectorDevice[] readProjectors = ProjectorDevice.read(tempFile.getAbsolutePath());

        assertEquals(1, readCameras.length);
        assertEquals("camera_device", readCameras[0].getSettings().getName());
        assertEquals(640, readCameras[0].imageWidth);
        assertEquals(480, readCameras[0].imageHeight);

        assertEquals(1, readProjectors.length);
        assertEquals("projector_device", readProjectors[0].getSettings().getName());
        assertEquals(1280, readProjectors[0].imageWidth);
        assertEquals(720, readProjectors[0].imageHeight);
    }
}
